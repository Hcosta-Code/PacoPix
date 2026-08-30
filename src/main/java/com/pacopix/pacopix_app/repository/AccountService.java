package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public void dellAcont(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new RuntimeException("Conta bancária não encontrada.");
        }
        accountRepository.deleteById(id);
    }
}