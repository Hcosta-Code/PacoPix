package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account createAccount(Account account) {
        return accountRepository.save(account);
    }

    public Account updateAccount(Long id, Account updatedData) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada com ID: " + id));

        account.setAccountNumber(updatedData.getAccountNumber());
        if (updatedData.getBalance() != null) {
            account.setBalance(updatedData.getBalance());
        }

        return accountRepository.save(account);
    }

    public void dellAcont(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new RuntimeException("Conta bancária não encontrada.");
        }
        accountRepository.deleteById(id);
    }
}