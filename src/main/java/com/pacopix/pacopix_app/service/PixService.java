package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.enums.AccountStatus;
import com.pacopix.pacopix_app.enums.PixKeyType;
import com.pacopix.pacopix_app.enums.TransactionStatus;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.repository.PixTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import com.pacopix.pacopix_app.dto.pix.PixTransactionResponse;
import java.util.List;

import com.pacopix.pacopix_app.dto.pix.PixReportResponse;
import java.time.LocalDate;

@Service
public class PixService {
    private final AccountRepository accountRepository;
    private final PixKeyRepository pixKeyRepository;
    private final PixTransactionRepository pixTransactionRepository;
    private final NotificationService notificationService;

    public PixService(AccountRepository accountRepository, PixKeyRepository pixKeyRepository, PixTransactionRepository pixTransactionRepository, NotificationService notificationService) {
        this.accountRepository = accountRepository;
        this.pixKeyRepository = pixKeyRepository;
        this.pixTransactionRepository = pixTransactionRepository;
        this.notificationService = notificationService;
    }

    public PixKey generateRandomKey(Long accountId){
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new RuntimeException("conta não encotrada"));

        Optional<PixKey> existingKey = pixKeyRepository.findByAccountIdAndType(accountId,PixKeyType.RANDOM);

        if(existingKey.isPresent()){
            throw new RuntimeException("A conta já possui uma chave PIX aleatória");

        }

        String key = UUID.randomUUID().toString();

        PixKey pixKey = new PixKey();
        pixKey.setKey(key);
        pixKey.setType(PixKeyType.RANDOM);
        pixKey.setAccount(account);

        return pixKeyRepository.save(pixKey);

    }

    @Transactional
    public PixTransaction transferPix(Long sourceAccountId, String destinationKey, BigDecimal amount){
        Account sourceAccount = accountRepository.findById(sourceAccountId).orElseThrow(()-> new RuntimeException("conta não encotrada"));

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("A conta não está habilitada para realizar transferências");
        }

        PixKey pixKey = pixKeyRepository.findByKey(destinationKey).orElseThrow(()->new RuntimeException("chave pix não cadastrada"));

        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new RuntimeException("O valor deve ser maio que zero");
        }

        if(sourceAccount.getBalance().compareTo(amount) < 0){
            throw new RuntimeException("Saldo insuficiente");
        }

        Account destinationAccount = pixKey.getAccount();

        if(sourceAccount.getId().equals(destinationAccount.getId())){
            throw new RuntimeException("Não é possível enviar Pix para própria conta");
        }

        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException(
                    "A conta destinatária não está habilitada para receber Pix"
            );
        }

        PixTransaction transaction = new PixTransaction();

        transaction.setAmount(amount);
        transaction.setDestinationAccount(destinationAccount);
        transaction.setSourceAccount(sourceAccount);
        transaction.setCreatedAt(LocalDateTime.now());

        if (amount.compareTo(new BigDecimal("10000.00")) > 0) {

            transaction.setStatus(TransactionStatus.PENDING);

            if (amount.compareTo(new BigDecimal("14000.00")) > 0) {
                sourceAccount.setStatus(AccountStatus.BLOCKED);
            }

        } else {

            sourceAccount.setBalance(
                    sourceAccount.getBalance().subtract(amount)
            );

            destinationAccount.setBalance(
                    destinationAccount.getBalance().add(amount)
            );

            transaction.setStatus(TransactionStatus.COMPLETED);
        }

        PixTransaction savedTransaction = pixTransactionRepository.save(transaction);
        accountRepository.save(sourceAccount);

        if (savedTransaction.getStatus() == TransactionStatus.COMPLETED) {
            notificationService.notificarUsuarioTransacao(savedTransaction);
        }

        return savedTransaction;
    }

    @Transactional
    public void cancelTransaction(Long transactionId, Long accountId) {

        PixTransaction transaction = pixTransactionRepository
                .findById(transactionId)
                .orElseThrow(() ->
                        new RuntimeException("Transação não encontrada"));

        if (!transaction.getSourceAccount().getId().equals(accountId)) {
            throw new RuntimeException(
                    "Você não pode cancelar esta transação"
            );
        }

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new RuntimeException(
                    "Somente transações pendentes podem ser canceladas"
            );
        }

        transaction.setStatus(TransactionStatus.CANCELLED);

        pixTransactionRepository.save(transaction);
    }

    //@Transactional
    //public PixTransaction receivePix(Long sourceAccountId,String destinationKey,BigDecimal amount)
    @Transactional
    public List<PixTransactionResponse> listTransactionsByAccount(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new RuntimeException("Conta não encontrada");
        }
        return pixTransactionRepository.findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(accountId, accountId).stream().map(PixTransactionResponse::fromEntity).toList();
    }

    public PixReportResponse generateTransactionReport(
            Long accountId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (!accountRepository.existsById(accountId)) {
            throw new RuntimeException("Conta não encontrada");
        }

        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("A data inicial não pode ser posterior à data final");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        List<PixTransaction> transactions = pixTransactionRepository
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(
                        accountId,
                        accountId
                );

        BigDecimal totalSent = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;

        long sentTransactions = 0;
        long receivedTransactions = 0;

        for (PixTransaction transaction : transactions) {

            if (transaction.getStatus() != TransactionStatus.COMPLETED) {
                continue;
            }

            LocalDateTime createdAt = transaction.getCreatedAt();

            if (createdAt.isBefore(startDateTime) || !createdAt.isBefore(endDateTime)) {
                continue;
            }

            if (transaction.getSourceAccount().getId().equals(accountId)) {
                totalSent = totalSent.add(transaction.getAmount());
                sentTransactions++;
            }

            if (transaction.getDestinationAccount().getId().equals(accountId)) {
                totalReceived = totalReceived.add(transaction.getAmount());
                receivedTransactions++;
            }
        }

        BigDecimal totalMoved = totalSent.add(totalReceived);
        BigDecimal netBalance = totalReceived.subtract(totalSent);

        return new PixReportResponse(
                startDate,
                endDate,
                totalMoved,
                totalSent,
                totalReceived,
                netBalance,
                sentTransactions,
                receivedTransactions,
                sentTransactions + receivedTransactions
        );
    }

    public List<PixTransactionResponse> filtrarTransacoesPorData(
            LocalDate dataInicio,
            LocalDate dataFim
    ) {
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(LocalTime.MAX);

        return pixTransactionRepository.findByCreatedAtBetween(inicio, fim)
                .stream()
                .map(PixTransactionResponse::fromEntity)
                .toList();
    }
}
