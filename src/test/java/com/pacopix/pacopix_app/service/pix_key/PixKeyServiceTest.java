package com.pacopix.pacopix_app.service.pix_key;

import com.pacopix.pacopix_app.service.PixKeyService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PixKeyServiceTest {

    @Test
    void deveValidarCpfValido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("529.982.247-25");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarCpfInvalido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("529.982.247-26");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarCpfComNumerosRepetidos() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("111.111.111-11");

        assertFalse(resultado);
    }

    @Test
    void deveValidarCnpjValido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("11.222.333/0001-81");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarCnpjInvalido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("11.222.333/0001-82");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarCnpjComNumerosRepetidos() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("11.111.111/1111-11");

        assertFalse(resultado);
    }

    @Test
    void deveValidarEmailValido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("sueli@gmail.com");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarEmailInvalido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("sueli@");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarEmailSemArroba() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("sueli.gmail.com");

        assertFalse(resultado);
    }

    @Test
    void deveValidarTelefoneValido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("(88) 99999-9999");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarTelefoneInvalido() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("(88) 89999-9999");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarTelefoneComNumerosRepetidos() {

        PixKeyService service = new PixKeyService();

        boolean resultado = service.validationKey("(11) 11111-1111");

        assertFalse(resultado);
    }
}