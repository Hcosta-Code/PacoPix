package com.pacopix.pacopix_app.service;

import org.springframework.stereotype.Service;
import com.pacopix.pacopix_app.enums.PixKeyType;

@Service
public class PixKeyService {
    public boolean validationKey(String key) {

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

    // MÉTODOS AUXILIARES
    // 1.
    private String removeNonNumericCharacters(String value) {return value.replaceAll("\\D", "");}
    
    // 2.
    private PixKeyType identifyType(String key) {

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



    // VERIFICAR EMAIL
    private boolean validateEmail(String key) {
        return key.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    // VERIFICAR CPF
    private boolean validateCpf(String key) {

        String cpf = removeNonNumericCharacters(key);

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

        return secondDigit == Character.getNumericValue(cpf.charAt(10));}

    // VERIFICAR CNPJ
    private boolean validateCnpj(String key) {
        String cnpj = removeNonNumericCharacters(key);

        // exclui chave cnpj que não tenham exatamente 14 digitos
        if (cnpj.length() != 14) {
            return false;
        }

        // verifica se a chave recebida é uma sequencia de numeros iguais, e, se sim, exclui
        if (cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }

        // calculo do cnpj
        int sum = 0;
        int[] fistDigitWeights = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        for (int i = 0; i < 12; i++) {
            sum += Character.getNumericValue(cnpj.charAt(i)) * fistDigitWeights[i];
        }

        int rest = sum % 11;
        int fistDigit = rest < 2 ? 0 : 11 - rest;

        if (fistDigit != Character.getNumericValue(cnpj.charAt(12))) {
            return false;
        }

        sum = 0;
        int[] secondDigitWeights = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        for (int i = 0; i < 13; i++) {
            sum += Character.getNumericValue(cnpj.charAt(i)) * secondDigitWeights[i];
        }

        rest = sum % 11;
        int secondDigit = rest < 2 ? 0 : 11 - rest;

        return secondDigit == Character.getNumericValue(cnpj.charAt(13));
    }

    // VERIFICAR TELEFONE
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
