package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.entity.PixScheduledTransaction;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.enums.AccountStatus;
import com.pacopix.pacopix_app.enums.PixScheduledStatus;
import com.pacopix.pacopix_app.enums.TransactionStatus;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.repository.PixScheduledTransactionRepository;
import com.pacopix.pacopix_app.repository.PixTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PixScheduledServiceTest {

    @Mock
    private PixScheduledTransactionRepository scheduledRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PixKeyRepository pixKeyRepository;

    @Mock
    private PixTransactionRepository pixTransactionRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private PixScheduledService scheduledService;

    private Account sourceAccount;
    private Account destinationAccount;
    private PixKey destinationPixKey;

    @BeforeEach
    void setUp() {
        sourceAccount = new Account();
        sourceAccount.setId(1L);
        sourceAccount.setAccountNumber("000001");
        sourceAccount.setStatus(AccountStatus.ACTIVE);
        sourceAccount.setBalance(new BigDecimal("1000.00"));

        destinationAccount = new Account();
        destinationAccount.setId(2L);
        destinationAccount.setAccountNumber("000002");
        destinationAccount.setStatus(AccountStatus.ACTIVE);
        destinationAccount.setBalance(new BigDecimal("500.00"));

        destinationPixKey = new PixKey();
        destinationPixKey.setKey("destino@pacopix.com");
        destinationPixKey.setAccount(destinationAccount);
    }

    @Test
    void shouldSchedulePixSuccessfullyWhenDataIsValid() {
        LocalDateTime future = LocalDateTime.now().plusDays(2);
        BigDecimal amount = new BigDecimal("150.00");
        String desc = "Pagamento futuro";

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
        when(pixKeyRepository.findByKey("destino@pacopix.com")).thenReturn(Optional.of(destinationPixKey));
        when(scheduledRepository.save(any(PixScheduledTransaction.class))).thenAnswer(i -> i.getArgument(0));

        PixScheduledTransaction result = scheduledService.schedulePix(
                1L, "destino@pacopix.com", amount, desc, future
        );

        assertNotNull(result);
        assertEquals(PixScheduledStatus.PENDING, result.getStatus());
        assertEquals(amount, result.getAmount());
        assertEquals(desc, result.getDescription());
        assertEquals(future, result.getScheduledDateTime());
        assertEquals(sourceAccount, result.getSourceAccount());
        assertEquals(destinationAccount, result.getDestinationAccount());

        verify(scheduledRepository).save(any(PixScheduledTransaction.class));
        verify(notificationRepository).save(any());
    }

    @Test
    void shouldThrowExceptionWhenAmountIsZeroOrNegative() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);

        RuntimeException exZero = assertThrows(
                RuntimeException.class,
                () -> scheduledService.schedulePix(1L, "destino@pacopix.com", BigDecimal.ZERO, "desc", future)
        );
        assertEquals("O valor deve ser maior que zero.", exZero.getMessage());

        RuntimeException exNeg = assertThrows(
                RuntimeException.class,
                () -> scheduledService.schedulePix(1L, "destino@pacopix.com", new BigDecimal("-10.00"), "desc", future)
        );
        assertEquals("O valor deve ser maior que zero.", exNeg.getMessage());

        verifyNoInteractions(accountRepository, pixKeyRepository, scheduledRepository);
    }

    @Test
    void shouldThrowExceptionWhenScheduledDateTimeIsInThePast() {
        LocalDateTime past = LocalDateTime.now().minusHours(1);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> scheduledService.schedulePix(1L, "destino@pacopix.com", new BigDecimal("50.00"), "desc", past)
        );
        assertEquals("A data e hora do agendamento devem ser futuras.", ex.getMessage());

        verifyNoInteractions(accountRepository, pixKeyRepository, scheduledRepository);
    }

    @Test
    void shouldThrowExceptionWhenSourceAccountIsInactive() {
        sourceAccount.setStatus(AccountStatus.BLOCKED);
        LocalDateTime future = LocalDateTime.now().plusDays(1);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> scheduledService.schedulePix(1L, "destino@pacopix.com", new BigDecimal("50.00"), "desc", future)
        );
        assertEquals("A conta não está habilitada para realizar transferências.", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenDestinationKeyNotFound() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
        when(pixKeyRepository.findByKey("inexistente@pix.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> scheduledService.schedulePix(1L, "inexistente@pix.com", new BigDecimal("50.00"), "desc", future)
        );
        assertEquals("Chave PIX não cadastrada.", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenSchedulingToSameAccount() {
        destinationPixKey.setAccount(sourceAccount);
        LocalDateTime future = LocalDateTime.now().plusDays(1);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sourceAccount));
        when(pixKeyRepository.findByKey("destino@pacopix.com")).thenReturn(Optional.of(destinationPixKey));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> scheduledService.schedulePix(1L, "destino@pacopix.com", new BigDecimal("50.00"), "desc", future)
        );
        assertEquals("Não é possível agendar PIX para a própria conta.", ex.getMessage());
    }

    @Test
    void shouldCancelScheduledPixSuccessfully() {
        PixScheduledTransaction scheduled = new PixScheduledTransaction();
        scheduled.setId(10L);
        scheduled.setSourceAccount(sourceAccount);
        scheduled.setStatus(PixScheduledStatus.PENDING);
        scheduled.setAmount(new BigDecimal("100.00"));

        when(scheduledRepository.findById(10L)).thenReturn(Optional.of(scheduled));

        scheduledService.cancelScheduledPix(10L, 1L);

        assertEquals(PixScheduledStatus.CANCELLED, scheduled.getStatus());
        verify(scheduledRepository).save(scheduled);
        verify(notificationRepository).save(any());
    }

    @Test
    void shouldThrowExceptionWhenCancellingNonPendingSchedule() {
        PixScheduledTransaction scheduled = new PixScheduledTransaction();
        scheduled.setId(10L);
        scheduled.setSourceAccount(sourceAccount);
        scheduled.setStatus(PixScheduledStatus.COMPLETED);

        when(scheduledRepository.findById(10L)).thenReturn(Optional.of(scheduled));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> scheduledService.cancelScheduledPix(10L, 1L)
        );
        assertEquals("Apenas agendamentos pendentes podem ser cancelados.", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenCancellingScheduleFromDifferentAccount() {
        PixScheduledTransaction scheduled = new PixScheduledTransaction();
        scheduled.setId(10L);
        scheduled.setSourceAccount(destinationAccount);
        scheduled.setStatus(PixScheduledStatus.PENDING);

        when(scheduledRepository.findById(10L)).thenReturn(Optional.of(scheduled));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> scheduledService.cancelScheduledPix(10L, 1L)
        );
        assertEquals("Você não tem permissão para cancelar este agendamento.", ex.getMessage());
    }

    @Test
    void shouldExecuteScheduledTransactionSuccessfully() {
        PixScheduledTransaction scheduled = new PixScheduledTransaction();
        scheduled.setId(100L);
        scheduled.setSourceAccount(sourceAccount);
        scheduled.setDestinationKey("destino@pacopix.com");
        scheduled.setAmount(new BigDecimal("200.00"));
        scheduled.setStatus(PixScheduledStatus.PENDING);

        when(scheduledRepository.findById(100L)).thenReturn(Optional.of(scheduled));
        when(pixKeyRepository.findByKey("destino@pacopix.com")).thenReturn(Optional.of(destinationPixKey));
        when(pixTransactionRepository.save(any(PixTransaction.class))).thenAnswer(i -> {
            PixTransaction t = i.getArgument(0);
            t.setId(500L);
            return t;
        });

        boolean executed = scheduledService.executeScheduledTransaction(100L);

        assertTrue(executed);
        assertEquals(PixScheduledStatus.COMPLETED, scheduled.getStatus());
        assertNotNull(scheduled.getExecutedAt());
        assertNotNull(scheduled.getPixTransaction());
        assertEquals(new BigDecimal("800.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("700.00"), destinationAccount.getBalance());

        verify(pixTransactionRepository).save(any(PixTransaction.class));
        verify(accountRepository).save(sourceAccount);
        verify(accountRepository).save(destinationAccount);
        verify(scheduledRepository).save(scheduled);
        verify(notificationService).notificarUsuarioTransacao(any(PixTransaction.class));
    }

    @Test
    void shouldFailExecutionWhenSourceAccountHasInsufficientBalance() {
        sourceAccount.setBalance(new BigDecimal("50.00"));

        PixScheduledTransaction scheduled = new PixScheduledTransaction();
        scheduled.setId(101L);
        scheduled.setSourceAccount(sourceAccount);
        scheduled.setDestinationKey("destino@pacopix.com");
        scheduled.setAmount(new BigDecimal("200.00"));
        scheduled.setStatus(PixScheduledStatus.PENDING);

        when(scheduledRepository.findById(101L)).thenReturn(Optional.of(scheduled));

        boolean executed = scheduledService.executeScheduledTransaction(101L);

        assertFalse(executed);
        assertEquals(PixScheduledStatus.FAILED, scheduled.getStatus());
        assertEquals("Saldo insuficiente para efetivar o agendamento.", scheduled.getFailureReason());
        assertNotNull(scheduled.getExecutedAt());
        assertEquals(new BigDecimal("50.00"), sourceAccount.getBalance());

        verifyNoInteractions(pixTransactionRepository);
        verify(scheduledRepository).save(scheduled);
        verify(notificationRepository).save(any());
    }

    @Test
    void shouldPreventDuplicateExecutionWhenScheduleIsNotPending() {
        PixScheduledTransaction scheduled = new PixScheduledTransaction();
        scheduled.setId(102L);
        scheduled.setStatus(PixScheduledStatus.COMPLETED);

        when(scheduledRepository.findById(102L)).thenReturn(Optional.of(scheduled));

        boolean executed = scheduledService.executeScheduledTransaction(102L);

        assertFalse(executed);
        verifyNoInteractions(accountRepository, pixTransactionRepository);
        verify(scheduledRepository, never()).save(scheduled);
    }
}
