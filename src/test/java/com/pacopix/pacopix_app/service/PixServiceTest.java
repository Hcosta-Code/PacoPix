package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.enums.TransactionStatus;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.repository.PixTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

        assertEquals("Conta não encontrada", exception.getMessage());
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
}