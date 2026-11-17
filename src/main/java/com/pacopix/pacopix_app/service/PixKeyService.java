package com.pacopix.pacopix_app.service;

import org.springframework.stereotype.Service;

import com.pacopix.pacopix_app.enums.PixKeyType;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;

@Service
public class PixKeyService {

    private final PixKeyRepository pixKeyRepository;
    private final AccountRepository accountRepository;

    public PixKeyService(
            PixKeyRepository pixKeyRepository,
            AccountRepository accountRepository) {
        this.pixKeyRepository = pixKeyRepository;
        this.accountRepository = accountRepository;
    }

    public PixKey associarChave(String key, Long accountId) {

        if (!validationKey(key)) {
            throw new RuntimeException("Chave PIX inválida.");
        }

        if (pixKeyRepository.findByKey(key).isPresent()) {
            throw new RuntimeException("Chave PIX já cadastrada.");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new RuntimeException("Conta bancária não encontrada."));

        PixKeyType type = identifyType(key);

        PixKey pixKey = new PixKey();
        pixKey.setKey(key);
        pixKey.setType(type);
        pixKey.setAccount(account);

        return pixKeyRepository.save(pixKey);
    }

    public boolean validationKey(String key) {

        if (key == null || key.isBlank()) {
            return false;
        }

        PixKeyType type = identifyType(key);

        return switch (type) {
            case EMAIL -> validateEmail(key);
            case CPF -> validateCpf(key);
            case CNPJ -> validateCnpj(key);
            case PHONE -> validatePhone(key);
            case RANDOM -> true;
            case INVALID -> false;
        };
    }
    public void excluirChave(Long id, Long accountId) {

        PixKey pixKey = pixKeyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Chave PIX não encontrada."));

        if (!pixKey.getAccount().getId().equals(accountId)) {
            throw new RuntimeException(
                    "Essa chave não pertence à conta."
            );
        }

        pixKeyRepository.delete(pixKey);
    }

    public PixKey alterarChave(Long id, Long accountId, String newKey) {
        newKey = newKey == null ? null : newKey.trim();
        if (!validationKey(newKey)) {
            throw new RuntimeException("Chave PIX inválida.");
        }

        PixKey pixKey = pixKeyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chave PIX não encontrada."));

        if (!pixKey.getAccount().getId().equals(accountId)) {
            throw new RuntimeException("Essa chave não pertence à conta.");
        }

        if (pixKey.getType() == PixKeyType.RANDOM) {
            throw new RuntimeException("Chaves aleatórias não podem ser editadas. Gere uma nova chave.");
        }

        pixKeyRepository.findByKey(newKey)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new RuntimeException("Chave PIX já cadastrada.");
                });

        pixKey.setKey(newKey);
        pixKey.setType(identifyType(newKey));
        return pixKeyRepository.save(pixKey);
    }

    private String removeNonNumericCharacters(String value) {
        return value.replaceAll("\\D", "");
    }

    private PixKeyType identifyType(String key) {

        if (key.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) {
            return PixKeyType.RANDOM;
        }

        if (validateEmail(key)) {
            return PixKeyType.EMAIL;
        }

        if (key.matches("\\d{11}") ||
                key.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            return PixKeyType.CPF;
        }

        if (key.matches("\\d{14}") ||
                key.matches("\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}")) {
            return PixKeyType.CNPJ;
        }

        if (key.matches("\\(\\d{2}\\) 9\\d{4}-\\d{4}")) {
            return PixKeyType.PHONE;
        }

        return PixKeyType.INVALID;
    }

    private boolean validateEmail(String key) {
        return key.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean validateCpf(String key) {

        String cpf = removeNonNumericCharacters(key);

        if (cpf.length() != 11) {
            return false;
        }

        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        int sum = 0;

        for (int i = 0; i < 9; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }

        int rest = sum % 11;
        int fistDigit = rest < 2 ? 0 : 11 - rest;

        if (fistDigit != Character.getNumericValue(cpf.charAt(9))) {
            return false;
        }

        sum = 0;

        for (int i = 0; i < 10; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }

        rest = sum % 11;
        int secondDigit = rest < 2 ? 0 : 11 - rest;

        return secondDigit == Character.getNumericValue(cpf.charAt(10));
    }

    private boolean validateCnpj(String key) {

        String cnpj = removeNonNumericCharacters(key);

        if (cnpj.length() != 14) {
            return false;
        }

        if (cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }

        int sum = 0;
        int[] fistDigitWeights = {
                5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2
        };

        for (int i = 0; i < 12; i++) {
            sum += Character.getNumericValue(cnpj.charAt(i))
                    * fistDigitWeights[i];
        }

        int rest = sum % 11;
        int fistDigit = rest < 2 ? 0 : 11 - rest;

        if (fistDigit != Character.getNumericValue(cnpj.charAt(12))) {
            return false;
        }

        sum = 0;

        int[] secondDigitWeights = {
                6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2
        };

        for (int i = 0; i < 13; i++) {
            sum += Character.getNumericValue(cnpj.charAt(i))
                    * secondDigitWeights[i];
        }

        rest = sum % 11;
        int secondDigit = rest < 2 ? 0 : 11 - rest;

        return secondDigit == Character.getNumericValue(cnpj.charAt(13));
    }

    private boolean validatePhone(String key) {

        String phone = removeNonNumericCharacters(key);

        if (phone.length() != 11) {
            return false;
        }

        if (phone.charAt(2) != '9') {
            return false;
        }

        if (phone.matches("(\\d)\\1{10}")) {
            return false;
        }

        return true;
    }
}
