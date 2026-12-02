package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.dto.pix.PixReportResponse;
import com.pacopix.pacopix_app.dto.pix.PixTransactionResponse;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.Notification;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.enums.AccountStatus;
import com.pacopix.pacopix_app.enums.PixKeyType;
import com.pacopix.pacopix_app.enums.TransactionStatus;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.repository.PixTransactionRepository;
import io.micrometer.core.instrument.Counter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PixService {
    private final AccountRepository accountRepository;
    private final PixKeyRepository pixKeyRepository;
    private final PixTransactionRepository pixTransactionRepository;
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityHistoryService activityHistoryService;
    private final Counter pixTransfersCounter;
    private final AccountService accountService;

    public PixService(AccountRepository accountRepository,
                      PixKeyRepository pixKeyRepository,
                      PixTransactionRepository pixTransactionRepository,
                      NotificationService notificationService,
                      NotificationRepository notificationRepository,
                      PasswordEncoder passwordEncoder,
                      ActivityHistoryService activityHistoryService,
                      Counter pixTransfersCounter,
                      AccountService accountService) {
        this.accountService = accountService;
        this.accountRepository = accountRepository;
        this.pixKeyRepository = pixKeyRepository;
        this.pixTransactionRepository = pixTransactionRepository;
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
        this.activityHistoryService = activityHistoryService;
        this.pixTransfersCounter = pixTransfersCounter;
    }

    public PixKey generateRandomKey(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada."));

        Optional<PixKey> existingKey = pixKeyRepository.findByAccountIdAndType(accountId, PixKeyType.RANDOM);

        if (existingKey.isPresent()) {
            PixKey pixKey = existingKey.get();
            pixKey.setKey(UUID.randomUUID().toString());
            return pixKeyRepository.save(pixKey);
        }

        String key = UUID.randomUUID().toString();

        PixKey pixKey = new PixKey();
        pixKey.setKey(key);
        pixKey.setType(PixKeyType.RANDOM);
        pixKey.setAccount(account);

        return pixKeyRepository.save(pixKey);
    }

    @Transactional
    public PixTransaction transferPix(Long sourceAccountId, String destinationKey, BigDecimal amount) {
        return transferPix(sourceAccountId, destinationKey, amount, null, null, null);
    }

    @Transactional
    public PixTransaction transferPix(Long sourceAccountId, String destinationKey, BigDecimal amount,
                                      Double latitude, Double longitude, String locationDescription) {
        if (latitude != null && (latitude < -90.0 || latitude > 90.0)) {
            throw new RuntimeException("Latitude inválida.");
        }
        if (longitude != null && (longitude < -180.0 || longitude > 180.0)) {
            throw new RuntimeException("Longitude inválida.");
        }

        Account sourceAccount = accountRepository.findById(sourceAccountId)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada."));

        if (sourceAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("A conta não está habilitada para realizar transferências.");
        }

        PixKey pixKey = pixKeyRepository.findByKey(destinationKey)
                .orElseThrow(() -> new RuntimeException("Chave PIX não cadastrada."));

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("O valor deve ser maior que zero.");
        }

        LocalDate today = LocalDate.now();
        BigDecimal amountSentToday = pixTransactionRepository
                .findBySourceAccount_IdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                        sourceAccountId,
                        today.atStartOfDay(),
                        today.plusDays(1).atStartOfDay()
                )
                .stream()
                .filter(existing -> existing.getStatus() == TransactionStatus.COMPLETED
                        || existing.getStatus() == TransactionStatus.PENDING)
                .map(PixTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (amountSentToday.add(amount).compareTo(sourceAccount.getDailyPixLimit()) > 0) {
            throw new RuntimeException(
                    "O limite diário de transferências é R$ " + sourceAccount.getDailyPixLimit()
                            + ". Já foram utilizados R$ " + amountSentToday + " hoje."
            );
        }

        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Saldo insuficiente.");
        }

        Account destinationAccount = pixKey.getAccount();

        if (sourceAccount.getId().equals(destinationAccount.getId())) {
            throw new RuntimeException("Não é possível enviar PIX para a própria conta.");
        }

        if (destinationAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("A conta destinatária não está habilitada para receber PIX.");
        }

        PixTransaction transaction = new PixTransaction();
        transaction.setAmount(amount);
        transaction.setDestinationAccount(destinationAccount);
        transaction.setSourceAccount(sourceAccount);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setLatitude(latitude);
        transaction.setLongitude(longitude);
        transaction.setLocationDescription(locationDescription);

        if (amount.compareTo(new BigDecimal("10000.00")) > 0) {
            transaction.setStatus(TransactionStatus.PENDING);

            if (amount.compareTo(new BigDecimal("14000.00")) > 0) {
                sourceAccount.setStatus(AccountStatus.BLOCKED);

                Notification notifBloqueio = new Notification();
                notifBloqueio.setAccount(sourceAccount);
                notifBloqueio.setMessage("Sua conta está bloqueada preventivamente devido à transação de R$ " + amount + ".");
                notifBloqueio.setCreatedAt(LocalDateTime.now());
                notificationRepository.save(notifBloqueio);
            } else {
                Notification notifPendencia = new Notification();
                notifPendencia.setAccount(sourceAccount);
                notifPendencia.setMessage("Existe uma transação de R$ " + amount + " precisando de aprovação.");
                notifPendencia.setCreatedAt(LocalDateTime.now());
                notificationRepository.save(notifPendencia);
            }
        } else {
            sourceAccount.setBalance(sourceAccount.getBalance().subtract(amount));
            destinationAccount.setBalance(destinationAccount.getBalance().add(amount));
            transaction.setStatus(TransactionStatus.COMPLETED);
        }

        PixTransaction savedTransaction = pixTransactionRepository.save(transaction);
        accountRepository.save(sourceAccount);

        if (savedTransaction.getStatus() == TransactionStatus.COMPLETED) {
            notificationService.notificarUsuarioTransacao(savedTransaction);
            activityHistoryService.registrarAtividade(
                    sourceAccount.getUser().getEmail(),
                    "PIX_SENT",
                    "Você enviou R$ " + amount + " via Pix."
            );

            activityHistoryService.registrarAtividade(
                    destinationAccount.getUser().getEmail(),
                    "PIX_RECEIVED",
                    "Você recebeu R$ " + amount + " via Pix."
            );

            pixTransfersCounter.increment();
        }

        return savedTransaction;
    }

    @Transactional
    public void desbloquearContaPorTransacao(Long transactionId, Long accountId) {
        PixTransaction transaction = pixTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transação não encontrada."));

        Account sourceAccount = transaction.getSourceAccount();

        if (!sourceAccount.getId().equals(accountId)) {
            throw new RuntimeException("Você não tem permissão para realizar esta operação.");
        }

        if (sourceAccount.getStatus() == AccountStatus.BLOCKED) {
            sourceAccount.setStatus(AccountStatus.ACTIVE);
            accountRepository.save(sourceAccount);

            Notification notification = new Notification();
            notification.setAccount(sourceAccount);
            notification.setMessage("Sua conta foi desbloqueada com sucesso. A transação continua pendente para sua decisão.");
            notification.setCreatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
    }

    @Transactional
    public PixTransaction aprovarTransacaoPendente(Long transactionId, Long accountId, String pin) {
        if (pin == null || pin.trim().isEmpty()) {
            throw new RuntimeException("O PIN da conta é obrigatório para aprovar a transação.");
        }

        PixTransaction transaction = pixTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transação não encontrada."));

        Account sourceAccount = transaction.getSourceAccount();

        if (!sourceAccount.getId().equals(accountId)) {
            throw new RuntimeException("Você não tem permissão para aprovar esta transação.");
        }

        if (sourceAccount.getStatus() == AccountStatus.BLOCKED) {
            throw new RuntimeException("A conta está bloqueada. É necessário clicar em 'Desbloquear Conta' antes de aprovar a transação.");
        }

        boolean isPinValid = passwordEncoder.matches(pin.trim(), sourceAccount.getTransactionPinHash())
                || pin.trim().equals(sourceAccount.getTransactionPinHash());

        if (!isPinValid) {
            throw new RuntimeException("PIN incorreto. Operação não autorizada.");
        }

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new RuntimeException("Somente transações pendentes podem ser aprovadas.");
        }

        if (sourceAccount.getBalance().compareTo(transaction.getAmount()) < 0) {
            throw new RuntimeException("Saldo insuficiente para concluir a transação.");
        }

        Account destinationAccount = transaction.getDestinationAccount();

        sourceAccount.setBalance(sourceAccount.getBalance().subtract(transaction.getAmount()));
        destinationAccount.setBalance(destinationAccount.getBalance().add(transaction.getAmount()));

        transaction.setStatus(TransactionStatus.COMPLETED);

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);
        PixTransaction savedTransaction = pixTransactionRepository.save(transaction);

        notificationService.notificarUsuarioTransacao(savedTransaction);
        pixTransfersCounter.increment();

        activityHistoryService.registrarAtividade(
                sourceAccount.getUser().getEmail(),
                "PIX_SENT",
                "Você enviou R$ " + transaction.getAmount() + " via Pix."
        );

        activityHistoryService.registrarAtividade(
                destinationAccount.getUser().getEmail(),
                "PIX_RECEIVED",
                "Você recebeu R$ " + transaction.getAmount() + " via Pix."
        );

        return savedTransaction;
    }

    @Transactional
    public void cancelTransaction(Long transactionId, Long accountId) {
        PixTransaction transaction = pixTransactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transação não encontrada."));

        Account sourceAccount = transaction.getSourceAccount();

        if (!sourceAccount.getId().equals(accountId)) {
            throw new RuntimeException("Você não pode cancelar esta transação.");
        }

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new RuntimeException("Somente transações pendentes podem ser canceladas.");
        }

        transaction.setStatus(TransactionStatus.CANCELLED);

        if (sourceAccount.getStatus() == AccountStatus.BLOCKED) {
            sourceAccount.setStatus(AccountStatus.ACTIVE);
            accountRepository.save(sourceAccount);
        }

        pixTransactionRepository.save(transaction);

        activityHistoryService.registrarAtividade(
                sourceAccount.getUser().getEmail(),
                "PIX_CANCELLED",
                "Você cancelou uma transferência Pix de R$ " + transaction.getAmount() + "."
        );
    }

    @Transactional
    public void estornarTransacao(Long transactionId, Long accountId) {
        accountService.findMyAccount(accountId);

        PixTransaction transaction = pixTransactionRepository.findByIdForUpdate(transactionId)
                .orElseThrow(() -> new RuntimeException("Transação não encontrada."));

        if (!transaction.getSourceAccount().getId().equals(accountId)) {
            throw new RuntimeException("Você não tem permissão para estornar esta transação.");
        }

        if (transaction.getStatus() != TransactionStatus.COMPLETED) {
            throw new RuntimeException("Somente transações concluídas podem ser estornadas.");
        }

        Long sourceAccountId = transaction.getSourceAccount().getId();
        Long destinationAccountId = transaction.getDestinationAccount().getId();

        Account sourceAccount;
        Account destinationAccount;

        if (sourceAccountId < destinationAccountId) {
            sourceAccount = accountRepository.findByIdForUpdate(sourceAccountId)
                    .orElseThrow(() -> new RuntimeException("Conta de origem não encontrada."));

            destinationAccount = accountRepository.findByIdForUpdate(destinationAccountId)
                    .orElseThrow(() -> new RuntimeException("Conta de destino não encontrada."));
        } else {
            destinationAccount = accountRepository.findByIdForUpdate(destinationAccountId)
                    .orElseThrow(() -> new RuntimeException("Conta de destino não encontrada."));

            sourceAccount = accountRepository.findByIdForUpdate(sourceAccountId)
                    .orElseThrow(() -> new RuntimeException("Conta de origem não encontrada."));
        }

        BigDecimal amount = transaction.getAmount();

        if (destinationAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Saldo insuficiente na conta de destino para realizar o estorno.");
        }

        destinationAccount.setBalance(destinationAccount.getBalance().subtract(amount));
        sourceAccount.setBalance(sourceAccount.getBalance().add(amount));

        transaction.setStatus(TransactionStatus.REFUNDED);

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);
        pixTransactionRepository.save(transaction);
    }

    @Transactional
    public List<PixTransactionResponse> listTransactionsByAccount(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new RuntimeException("Conta não encontrada.");
        }
        return pixTransactionRepository.findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(accountId, accountId)
                .stream()
                .map(PixTransactionResponse::fromEntity)
                .toList();
    }

    public PixReportResponse generateTransactionReport(Long accountId, LocalDate startDate, LocalDate endDate) {
        if (!accountRepository.existsById(accountId)) {
            throw new RuntimeException("Conta não encontrada.");
        }

        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("A data inicial não pode ser posterior à data final.");
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        List<PixTransaction> transactions = pixTransactionRepository
                .findBySourceAccount_IdOrDestinationAccount_IdOrderByCreatedAtDesc(accountId, accountId);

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
                startDate, endDate, totalMoved, totalSent, totalReceived,
                netBalance, sentTransactions, receivedTransactions,
                sentTransactions + receivedTransactions
        );
    }

    public List<PixTransactionResponse> filtrarTransacoesPorData(LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(LocalTime.MAX);

        return pixTransactionRepository.findByCreatedAtBetween(inicio, fim)
                .stream()
                .map(PixTransactionResponse::fromEntity)
                .toList();
    }
}
