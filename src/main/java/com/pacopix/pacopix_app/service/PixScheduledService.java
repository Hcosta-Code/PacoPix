package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.dto.pix.PixScheduledResponse;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.Notification;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PixScheduledService {

    private final PixScheduledTransactionRepository scheduledRepository;
    private final AccountRepository accountRepository;
    private final PixKeyRepository pixKeyRepository;
    private final PixTransactionRepository pixTransactionRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    public PixScheduledService(
            PixScheduledTransactionRepository scheduledRepository,
            AccountRepository accountRepository,
            PixKeyRepository pixKeyRepository,
            PixTransactionRepository pixTransactionRepository,
            NotificationRepository notificationRepository,
            NotificationService notificationService) {
        this.scheduledRepository = scheduledRepository;
        this.accountRepository = accountRepository;
        this.pixKeyRepository = pixKeyRepository;
        this.pixTransactionRepository = pixTransactionRepository;
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public PixScheduledTransaction schedulePix(
            Long sourceAccountId,
            String destinationKey,
            BigDecimal amount,
            String description,
            LocalDateTime scheduledDateTime) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("O valor deve ser maior que zero.");
        }

        if (scheduledDateTime == null || !scheduledDateTime.isAfter(LocalDateTime.now())) {
            throw new RuntimeException("A data e hora do agendamento devem ser futuras.");
        }

        Account sourceAccount = accountRepository.findById(sourceAccountId)
                .orElseThrow(() -> new RuntimeException("Conta de origem não encontrada."));

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("A conta não está habilitada para realizar transferências.");
        }

        PixKey pixKey = pixKeyRepository.findByKey(destinationKey)
                .orElseThrow(() -> new RuntimeException("Chave PIX não cadastrada."));

        Account destinationAccount = pixKey.getAccount();

        if (sourceAccount.getId().equals(destinationAccount.getId())) {
            throw new RuntimeException("Não é possível agendar PIX para a própria conta.");
        }

        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("A conta destinatária não está habilitada para receber PIX.");
        }

        PixScheduledTransaction scheduled = new PixScheduledTransaction();
        scheduled.setSourceAccount(sourceAccount);
        scheduled.setDestinationAccount(destinationAccount);
        scheduled.setDestinationKey(destinationKey);
        scheduled.setAmount(amount);
        scheduled.setDescription(description != null ? description.trim() : null);
        scheduled.setScheduledDateTime(scheduledDateTime);
        scheduled.setCreatedAt(LocalDateTime.now());
        scheduled.setStatus(PixScheduledStatus.PENDING);

        PixScheduledTransaction saved = scheduledRepository.save(scheduled);

        Notification notification = new Notification();
        notification.setAccount(sourceAccount);
        notification.setMessage("PIX agendado com sucesso no valor de R$ " + amount + " para " + scheduledDateTime + ".");
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);

        return saved;
    }

    @Transactional
    public void cancelScheduledPix(Long scheduleId, Long accountId) {
        PixScheduledTransaction scheduled = scheduledRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Agendamento não encontrado."));

        if (!scheduled.getSourceAccount().getId().equals(accountId)) {
            throw new RuntimeException("Você não tem permissão para cancelar este agendamento.");
        }

        if (scheduled.getStatus() != PixScheduledStatus.PENDING) {
            throw new RuntimeException("Apenas agendamentos pendentes podem ser cancelados.");
        }

        scheduled.setStatus(PixScheduledStatus.CANCELLED);
        scheduledRepository.save(scheduled);

        Notification notification = new Notification();
        notification.setAccount(scheduled.getSourceAccount());
        notification.setMessage("Agendamento de PIX de R$ " + scheduled.getAmount() + " foi cancelado.");
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<PixScheduledResponse> listScheduledByAccount(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new RuntimeException("Conta não encontrada.");
        }

        return scheduledRepository.findBySourceAccount_IdOrderByScheduledDateTimeDesc(accountId)
                .stream()
                .map(PixScheduledResponse::fromEntity)
                .toList();
    }

    @Transactional
    public boolean executeScheduledTransaction(Long scheduleId) {
        PixScheduledTransaction scheduled = scheduledRepository.findById(scheduleId)
                .orElse(null);

        if (scheduled == null || scheduled.getStatus() != PixScheduledStatus.PENDING) {
            return false;
        }

        Account sourceAccount = scheduled.getSourceAccount();

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            markScheduleAsFailed(scheduled, "Conta de origem inativa ou bloqueada no momento da execução.");
            return false;
        }

        if (sourceAccount.getBalance().compareTo(scheduled.getAmount()) < 0) {
            markScheduleAsFailed(scheduled, "Saldo insuficiente para efetivar o agendamento.");
            return false;
        }

        PixKey pixKey = pixKeyRepository.findByKey(scheduled.getDestinationKey()).orElse(null);
        if (pixKey == null) {
            markScheduleAsFailed(scheduled, "Chave PIX de destino não cadastrada.");
            return false;
        }

        Account destinationAccount = pixKey.getAccount();
        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            markScheduleAsFailed(scheduled, "Conta destinatária não habilitada para receber PIX.");
            return false;
        }

        if (sourceAccount.getId().equals(destinationAccount.getId())) {
            markScheduleAsFailed(scheduled, "Não é possível transferir para a própria conta.");
            return false;
        }

        sourceAccount.setBalance(sourceAccount.getBalance().subtract(scheduled.getAmount()));
        destinationAccount.setBalance(destinationAccount.getBalance().add(scheduled.getAmount()));

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        PixTransaction transaction = new PixTransaction();
        transaction.setAmount(scheduled.getAmount());
        transaction.setSourceAccount(sourceAccount);
        transaction.setDestinationAccount(destinationAccount);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.COMPLETED);

        PixTransaction savedTransaction = pixTransactionRepository.save(transaction);

        scheduled.setStatus(PixScheduledStatus.COMPLETED);
        scheduled.setExecutedAt(LocalDateTime.now());
        scheduled.setPixTransaction(savedTransaction);
        scheduled.setDestinationAccount(destinationAccount);
        scheduled.setFailureReason(null);
        scheduledRepository.save(scheduled);

        notificationService.notificarUsuarioTransacao(savedTransaction);

        Notification notification = new Notification();
        notification.setAccount(sourceAccount);
        notification.setMessage("PIX agendado de R$ " + scheduled.getAmount() + " para chave " + scheduled.getDestinationKey() + " foi executado com sucesso.");
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);

        return true;
    }

    private void markScheduleAsFailed(PixScheduledTransaction scheduled, String reason) {
        scheduled.setStatus(PixScheduledStatus.FAILED);
        scheduled.setExecutedAt(LocalDateTime.now());
        scheduled.setFailureReason(reason);
        scheduledRepository.save(scheduled);

        Notification notification = new Notification();
        notification.setAccount(scheduled.getSourceAccount());
        notification.setMessage("Falha ao executar PIX agendado de R$ " + scheduled.getAmount() + ": " + reason);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    public List<Long> findPendingDueScheduleIds() {
        return scheduledRepository.findByStatusAndScheduledDateTimeLessThanEqual(
                PixScheduledStatus.PENDING,
                LocalDateTime.now()
        ).stream().map(PixScheduledTransaction::getId).toList();
    }
}
