package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.enums.PixKeyType;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PixKeyServiceTest {

    private PixKeyService criarService() {
        PixKeyRepository pixKeyRepository = mock(PixKeyRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);

        return new PixKeyService(pixKeyRepository, accountRepository);
    }

    @Test
    void deveValidarCpfValido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("529.982.247-25");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarCpfInvalido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("529.982.247-26");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarCpfComNumerosRepetidos() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("111.111.111-11");

        assertFalse(resultado);
    }

    @Test
    void deveValidarCnpjValido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("11.222.333/0001-81");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarCnpjInvalido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("11.222.333/0001-82");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarCnpjComNumerosRepetidos() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("11.111.111/1111-11");

        assertFalse(resultado);
    }

    @Test
    void deveValidarEmailValido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("sueli@gmail.com");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarEmailInvalido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("sueli@");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarEmailSemArroba() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("sueli.gmail.com");

        assertFalse(resultado);
    }

    @Test
    void deveValidarTelefoneValido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("(88) 99999-9999");

        assertTrue(resultado);
    }

    @Test
    void deveRejeitarTelefoneInvalido() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("(88) 89999-9999");

        assertFalse(resultado);
    }

    @Test
    void deveRejeitarTelefoneComNumerosRepetidos() {
        PixKeyService service = criarService();

        boolean resultado = service.validationKey("(11) 11111-1111");

        assertFalse(resultado);
    }

    @Test
    void deveAssociarChaveValidaAConta() {
        PixKeyRepository pixKeyRepository = mock(PixKeyRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);

        PixKeyService service = new PixKeyService(
                pixKeyRepository,
                accountRepository
        );

        Account conta = new Account();

        when(pixKeyRepository.findByKey("sueli@gmail.com"))
                .thenReturn(Optional.empty());

        when(accountRepository.findById(1L))
                .thenReturn(Optional.of(conta));

        when(pixKeyRepository.save(any(PixKey.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PixKey resultado = service.associarChave(
                "sueli@gmail.com",
                1L
        );

        assertEquals("sueli@gmail.com", resultado.getKey());
        assertEquals(PixKeyType.EMAIL, resultado.getType());
        assertSame(conta, resultado.getAccount());

        verify(pixKeyRepository).save(any(PixKey.class));
    }

    @Test
    void deveRejeitarChaveJaCadastrada() {
        PixKeyRepository pixKeyRepository = mock(PixKeyRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);

        PixKeyService service = new PixKeyService(
                pixKeyRepository,
                accountRepository
        );

        when(pixKeyRepository.findByKey("sueli@gmail.com"))
                .thenReturn(Optional.of(new PixKey()));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.associarChave("sueli@gmail.com", 1L)
        );

        assertEquals("Chave PIX já cadastrada.", exception.getMessage());

        verify(pixKeyRepository, never()).save(any(PixKey.class));
    }

    @Test
    void deveRejeitarContaInexistente() {
        PixKeyRepository pixKeyRepository = mock(PixKeyRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);

        PixKeyService service = new PixKeyService(
                pixKeyRepository,
                accountRepository
        );

        when(pixKeyRepository.findByKey("sueli@gmail.com"))
                .thenReturn(Optional.empty());

        when(accountRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.associarChave("sueli@gmail.com", 1L)
        );

        assertEquals(
                "Conta bancária não encontrada.",
                exception.getMessage()
        );

        verify(pixKeyRepository, never()).save(any(PixKey.class));
    }

    @Test
    void deveRejeitarAssociacaoComChaveInvalida() {
        PixKeyRepository pixKeyRepository = mock(PixKeyRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);

        PixKeyService service = new PixKeyService(
                pixKeyRepository,
                accountRepository
        );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.associarChave("sueli@", 1L)
        );

        assertEquals("Chave PIX inválida.", exception.getMessage());

        verify(pixKeyRepository, never()).save(any(PixKey.class));
        verify(accountRepository, never()).findById(anyLong());
    }
}