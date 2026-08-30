package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.enums.PixKeyType;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class PixService {
    private final AccountRepository accountRepository;
    private final PixKeyRepository pixKeyRepository;

    public PixService(AccountRepository accountRepository, PixKeyRepository pixKeyRepository) {
        this.accountRepository = accountRepository;
        this.pixKeyRepository = pixKeyRepository;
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
}
