package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.dto.account.CreateAccountRequest;
import com.pacopix.pacopix_app.dto.account.UpdateAccountRequest;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.User;
import com.pacopix.pacopix_app.enums.AccountStatus;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PixKeyRepository pixKeyRepository;

    public AccountService(
            AccountRepository accountRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            PixKeyRepository pixKeyRepository) {

        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.pixKeyRepository = pixKeyRepository;
    }

    public Account createAccount(CreateAccountRequest request) {

        if (!request.pin().equals(request.pinConfirm())) {
            throw new IllegalArgumentException("Senhas não são iguais");
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        String pinHash = passwordEncoder.encode(request.pin());

        String accountNumber;

        do {
            accountNumber = String.format(
                    "%08d",
                    ThreadLocalRandom.current()
                            .nextInt(0, 100_000_000)
            );

        } while (accountRepository.existsByAccountNumber(accountNumber));

        Account account = new Account(
                accountNumber,
                user,
                pinHash
        );

        return accountRepository.save(account);
    }

    public Account updateAccount(
            Long id,
            UpdateAccountRequest request) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Conta não encontrada"));

        if (!request.pin().equals(request.pinConfirm())) {
            throw new IllegalArgumentException(
                    "Senhas não são iguais");
        }

        account.setTransactionPinHash(
                passwordEncoder.encode(request.pin())
        );

        return accountRepository.save(account);
    }

    public Account findById(Long id) {

        return accountRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Conta não encontrada"));
    }

    public List<Account> findByUser(User user) {

        return accountRepository.findByUser(user);
    }

    public List<Account> findMyAccounts() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        return accountRepository.findByUser(user);
    }

    public Account findMyAccount(Long accountId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new RuntimeException("Conta não encontrada"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "Conta não pertence ao usuário");
        }

        return account;
    }

    public boolean verifyTransactionPin(Long accountId, String pin) {
        if (pin == null || pin.isBlank()) {
            return false;
        }

        Account account = findMyAccount(accountId);
        return passwordEncoder.matches(pin, account.getTransactionPinHash());
    }

    public Account updateDailyPixLimit(Long accountId, BigDecimal dailyPixLimit) {
        if (dailyPixLimit == null || dailyPixLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O limite diário deve ser maior que zero.");
        }

        Account account = findMyAccount(accountId);
        account.setDailyPixLimit(dailyPixLimit);
        return accountRepository.save(account);
    }

    @Transactional
    public void closeAccount(Long accountId) {

        Account account = findMyAccount(accountId);

        pixKeyRepository.deleteByAccount(account);

        account.setStatus(AccountStatus.CLOSED);

        accountRepository.save(account);
    }
}
