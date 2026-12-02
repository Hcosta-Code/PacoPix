package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.entity.User;
import com.pacopix.pacopix_app.enums.AccountStatus;
import com.pacopix.pacopix_app.enums.TransactionStatus;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.repository.PixTransactionRepository;
import io.micrometer.core.instrument.Counter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PixServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PixKeyRepository pixKeyRepository;

    @Mock
    private PixTransactionRepository pixTransactionRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ActivityHistoryService activityHistoryService;

    @Mock
    private Counter pixTransfersCounter;

    @InjectMocks
    private PixService pixService;

    @Test
    void shouldThrowExceptionWhenAccountDoesNotExist() {
        Long accountId = 1L;

        when(accountRepository.existsById(accountId)).thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> pixService.listTransactionsByAccount(accountId)
        );

        assertEquals("Conta não encontrada.", exception.getMessage());
        verifyNoInteractions(pixTransactionRepository);
    }

    @Test
    void shouldReturnEmptyListWhenAccountHasNoTransactions() {
        Long accountId = 1L;

        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(pixTransactionRepository
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        accountId,
                        accountId
                ))
                .thenReturn(List.of());

        var responses = pixService.listTransactionsByAccount(accountId);

        assertTrue(responses.isEmpty());

        verify(pixTransactionRepository)
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        accountId,
                        accountId
                );
    }

    @Test
    void shouldListSentAndReceivedTransactions() {
        Long accountId = 1L;

        Account account = new Account();
        account.setId(1L);
        account.setAccountNumber("000001");

        Account otherAccount = new Account();
        otherAccount.setId(2L);
        otherAccount.setAccountNumber("000002");

        LocalDateTime receivedAt = LocalDateTime.of(2026, 9, 20, 11, 0);
        LocalDateTime sentAt = LocalDateTime.of(2026, 9, 20, 10, 30);

        PixTransaction receivedTransaction = new PixTransaction();
        receivedTransaction.setId(11L);
        receivedTransaction.setAmount(new BigDecimal("25.00"));
        receivedTransaction.setCreatedAt(receivedAt);
        receivedTransaction.setStatus(TransactionStatus.COMPLETED);
        receivedTransaction.setSourceAccount(otherAccount);
        receivedTransaction.setDestinationAccount(account);

        PixTransaction sentTransaction = new PixTransaction();
        sentTransaction.setId(10L);
        sentTransaction.setAmount(new BigDecimal("50.00"));
        sentTransaction.setCreatedAt(sentAt);
        sentTransaction.setStatus(TransactionStatus.COMPLETED);
        sentTransaction.setSourceAccount(account);
        sentTransaction.setDestinationAccount(otherAccount);

        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(pixTransactionRepository
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        accountId,
                        accountId
                ))
                .thenReturn(List.of(receivedTransaction, sentTransaction));

        var responses = pixService.listTransactionsByAccount(accountId);

        assertEquals(2, responses.size());

        assertEquals(11L, responses.get(0).id());
        assertEquals(new BigDecimal("25.00"), responses.get(0).amount());
        assertEquals(receivedAt, responses.get(0).createdAt());
        assertEquals(TransactionStatus.COMPLETED, responses.get(0).status());
        assertEquals(2L, responses.get(0).sourceAccountId());
        assertEquals("000002", responses.get(0).sourceAccountNumber());
        assertEquals(1L, responses.get(0).destinationAccountId());
        assertEquals("000001", responses.get(0).destinationAccountNumber());

        assertEquals(10L, responses.get(1).id());
        assertEquals(new BigDecimal("50.00"), responses.get(1).amount());
        assertEquals(sentAt, responses.get(1).createdAt());
        assertEquals(TransactionStatus.COMPLETED, responses.get(1).status());
        assertEquals(1L, responses.get(1).sourceAccountId());
        assertEquals("000001", responses.get(1).sourceAccountNumber());
        assertEquals(2L, responses.get(1).destinationAccountId());
        assertEquals("000002", responses.get(1).destinationAccountNumber());

        verify(pixTransactionRepository)
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        accountId,
                        accountId
                );
    }

    @Test
    void shouldThrowExceptionWhenLatitudeIsInvalid() {
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> pixService.transferPix(1L, "chave@pix.com", new BigDecimal("50.00"), 95.0, -46.6333, "SP")
        );

        assertEquals("Latitude inválida.", exception.getMessage());
        verifyNoInteractions(accountRepository, pixKeyRepository, pixTransactionRepository);
    }

    @Test
    void shouldThrowExceptionWhenLongitudeIsInvalid() {
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> pixService.transferPix(1L, "chave@pix.com", new BigDecimal("50.00"), -23.5505, -195.0, "SP")
        );

        assertEquals("Longitude inválida.", exception.getMessage());
        verifyNoInteractions(accountRepository, pixKeyRepository, pixTransactionRepository);
    }

    @Test
    void shouldSaveTransactionWithLocationSuccessfully() {
        Long sourceId = 1L;
        String destKey = "destino@pix.com";
        BigDecimal amount = new BigDecimal("50.00");
        Double latitude = -23.5505;
        Double longitude = -46.6333;
        String description = "São Paulo, SP";

        Account sourceAccount = new Account();
        sourceAccount.setId(sourceId);
        sourceAccount.setStatus(AccountStatus.ACTIVE);
        sourceAccount.setBalance(new BigDecimal("200.00"));

        Account destinationAccount = new Account();
        destinationAccount.setId(2L);
        destinationAccount.setStatus(AccountStatus.ACTIVE);
        destinationAccount.setBalance(new BigDecimal("100.00"));

        User sourceUser = new User();
        sourceUser.setEmail("origem@example.com");
        sourceAccount.setUser(sourceUser);

        User destinationUser = new User();
        destinationUser.setEmail("destino@example.com");
        destinationAccount.setUser(destinationUser);

        PixKey pixKey = new PixKey();
        pixKey.setKey(destKey);
        pixKey.setAccount(destinationAccount);

        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(sourceAccount));
        when(pixKeyRepository.findByKey(destKey)).thenReturn(Optional.of(pixKey));
        when(pixTransactionRepository.save(any(PixTransaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PixTransaction transaction = pixService.transferPix(sourceId, destKey, amount, latitude, longitude, description);

        assertNotNull(transaction);
        assertEquals(latitude, transaction.getLatitude());
        assertEquals(longitude, transaction.getLongitude());
        assertEquals(description, transaction.getLocationDescription());
        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("150.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("150.00"), destinationAccount.getBalance());

        verify(pixTransactionRepository).save(any(PixTransaction.class));
        verify(accountRepository).save(sourceAccount);
        verify(notificationService).notificarUsuarioTransacao(transaction);
        verify(pixTransfersCounter).increment();
    }

    @Test
    void shouldSaveTransactionWithoutLocationWhenLocationIsNull() {
        Long sourceId = 1L;
        String destKey = "destino@pix.com";
        BigDecimal amount = new BigDecimal("30.00");

        Account sourceAccount = new Account();
        sourceAccount.setId(sourceId);
        sourceAccount.setStatus(AccountStatus.ACTIVE);
        sourceAccount.setBalance(new BigDecimal("100.00"));

        Account destinationAccount = new Account();
        destinationAccount.setId(2L);
        destinationAccount.setStatus(AccountStatus.ACTIVE);
        destinationAccount.setBalance(new BigDecimal("50.00"));

        User sourceUser = new User();
        sourceUser.setEmail("origem@example.com");
        sourceAccount.setUser(sourceUser);

        User destinationUser = new User();
        destinationUser.setEmail("destino@example.com");
        destinationAccount.setUser(destinationUser);

        PixKey pixKey = new PixKey();
        pixKey.setKey(destKey);
        pixKey.setAccount(destinationAccount);

        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(sourceAccount));
        when(pixKeyRepository.findByKey(destKey)).thenReturn(Optional.of(pixKey));
        when(pixTransactionRepository.save(any(PixTransaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PixTransaction transaction = pixService.transferPix(sourceId, destKey, amount);

        assertNotNull(transaction);
        assertNull(transaction.getLatitude());
        assertNull(transaction.getLongitude());
        assertNull(transaction.getLocationDescription());
        assertEquals(TransactionStatus.COMPLETED, transaction.getStatus());
        assertEquals(new BigDecimal("70.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("80.00"), destinationAccount.getBalance());

        verify(pixTransactionRepository).save(any(PixTransaction.class));
        verify(pixTransfersCounter).increment();
    }

    @Test
    void shouldPreserveLocationWhenTransactionIsPendingDueToHighAmount() {
        Long sourceId = 1L;
        String destKey = "destino@pix.com";
        BigDecimal amount = new BigDecimal("11000.00");
        Double latitude = -23.5505;
        Double longitude = -46.6333;
        String description = "São Paulo, SP";

        Account sourceAccount = new Account();
        sourceAccount.setId(sourceId);
        sourceAccount.setStatus(AccountStatus.ACTIVE);
        sourceAccount.setBalance(new BigDecimal("20000.00"));

        Account destinationAccount = new Account();
        destinationAccount.setId(2L);
        destinationAccount.setStatus(AccountStatus.ACTIVE);
        destinationAccount.setBalance(new BigDecimal("5000.00"));

        PixKey pixKey = new PixKey();
        pixKey.setKey(destKey);
        pixKey.setAccount(destinationAccount);

        when(accountRepository.findById(sourceId)).thenReturn(Optional.of(sourceAccount));
        when(pixKeyRepository.findByKey(destKey)).thenReturn(Optional.of(pixKey));
        when(pixTransactionRepository.save(any(PixTransaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PixTransaction transaction = pixService.transferPix(sourceId, destKey, amount, latitude, longitude, description);

        assertNotNull(transaction);
        assertEquals(latitude, transaction.getLatitude());
        assertEquals(longitude, transaction.getLongitude());
        assertEquals(description, transaction.getLocationDescription());
        assertEquals(TransactionStatus.PENDING, transaction.getStatus());
        verify(notificationRepository).save(any());
        verify(pixTransactionRepository).save(any(PixTransaction.class));
        verify(pixTransfersCounter, never()).increment();
    }
}