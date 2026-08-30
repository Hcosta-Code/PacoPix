package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.enums.PixKeyType;
import org.springframework.stereotype.Service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;

@Service
public class PixKeyService {

    private final PixKeyRepository pixKeyRepository;
    private final AccountRepository accountRepository;

    public PixKeyService(PixKeyRepository pixKeyRepository, AccountRepository accountRepository) {
        this.pixKeyRepository = pixKeyRepository;
        this.accountRepository = accountRepository;
    }


    public PixKey associarChave(String chave, Long contaId) {

        if (!validarChave(chave)) {
            throw new RuntimeException("Chave PIX inválida.");
        }

        if (pixKeyRepository.findByKey(chave).isPresent()) {
            throw new RuntimeException("Chave PIX já cadastrada.");
        }

        Account conta = accountRepository.findById(contaId)
                .orElseThrow(() -> new RuntimeException("Conta bancária não encontrada."));

        PixKeyType tipo = identificarTipo(chave);

        PixKey pixKey = new PixKey();
        pixKey.setKey(chave);
        pixKey.setType(tipo);
        pixKey.setAccount(conta);

        return pixKeyRepository.save(pixKey);
    }

    public boolean validarChave(String chave) {

        PixKeyType tipo = identificarTipo(chave);

         return switch (tipo) {
            case EMAIL -> validarEmail(chave);
            case CPF -> validarCpf(chave);
            case CNPJ -> validarCnpj(chave);
            case TELEFONE -> validarTelefone(chave);
            case INVALIDA -> false;
        };
    }

    // MÉTODOS AUXILIARES
    // 1.
    private String removerCaracteresNaoNumericos(String valor) {
            return valor.replaceAll("\\D", "");
        }
    
    // 2.
    private PixKeyType identificarTipo(String chave) {

        if (validarEmail(chave)) {
            return PixKeyType.EMAIL;
        }

        if (chave.matches("\\d{11}") ||
                chave.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            return PixKeyType.CPF;
        }

        if (chave.matches("\\d{14}") ||
                chave.matches("\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}")) {
            return PixKeyType.CNPJ;
        }

        if (chave.matches("\\(\\d{2}\\) 9\\d{4}-\\d{4}")) {
            return PixKeyType.TELEFONE;
        }

        return PixKeyType.INVALIDA;
    }



    // VERIFICAR EMAIL
    private boolean validarEmail(String chave) {
        return chave.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    // VERIFICAR CPF
    private boolean validarCpf(String chave) {

        String cpf = removerCaracteresNaoNumericos(chave);

        // exclui chave cpf que não tenham exatamente 11 digitos
        if (cpf.length() != 11) {
            return false;
        }

        // verifica se a chave recebida é uma sequencia de numeros iguais (ex. 11111111111, 22222222222, ...), e, se sim, exclui  de cara essa ocorrencia pois não é cpf válido.
        // a expressão regular "(\\d)\\1{10}" foi obtida com ajuda de IA
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        //aqui se inicia o calculo do cpf
        //calculo pego pronto conforme as regras da Receita Federal
        int soma = 0;

        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }

        int resto = soma % 11;
        int primeiroDigito = resto < 2 ? 0 : 11 - resto;

        if (primeiroDigito != Character.getNumericValue(cpf.charAt(9))) {
            return false;
        }

        soma = 0;

        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }

        resto = soma % 11;
        int segundoDigito = resto < 2 ? 0 : 11 - resto;

        return segundoDigito == Character.getNumericValue(cpf.charAt(10));
        }

    // VERIFICAR CNPJ
    private boolean validarCnpj(String chave) {
        String cnpj = removerCaracteresNaoNumericos(chave);

        // exclui chave cnpj que não tenham exatamente 14 digitos
        if (cnpj.length() != 14) {
            return false;
        }

        // verifica se a chave recebida é uma sequencia de numeros iguais, e, se sim, exclui
        if (cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }

        // calculo do cnpj
        int soma = 0;
        int[] pesosPrimeiroDigito = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        for (int i = 0; i < 12; i++) {
            soma += Character.getNumericValue(cnpj.charAt(i)) * pesosPrimeiroDigito[i];
        }

        int resto = soma % 11;
        int primeiroDigito = resto < 2 ? 0 : 11 - resto;

        if (primeiroDigito != Character.getNumericValue(cnpj.charAt(12))) {
            return false;
        }

        soma = 0;
        int[] pesosSegundoDigito = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        for (int i = 0; i < 13; i++) {
            soma += Character.getNumericValue(cnpj.charAt(i)) * pesosSegundoDigito[i];
        }

        resto = soma % 11;
        int segundoDigito = resto < 2 ? 0 : 11 - resto;

        return segundoDigito == Character.getNumericValue(cnpj.charAt(13));
    }

    // VERIFICAR TELEFONE
    private boolean validarTelefone(String chave) {
        String telefone = removerCaracteresNaoNumericos(chave);

        if (telefone.length() != 11) {
            return false;
        }

        if (telefone.charAt(2) != '9') {
            return false;
        }

        if (telefone.matches("(\\d)\\1{10}")) {
            return false;
        }

        return true;
    }
}
