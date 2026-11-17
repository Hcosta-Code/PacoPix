package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.controller.AccountController;
import com.pacopix.pacopix_app.dto.user.CreateUserRequest;
import com.pacopix.pacopix_app.dto.user.UpdateUserRequest;
import com.pacopix.pacopix_app.dto.user.UserResponse;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.User;
import com.pacopix.pacopix_app.enums.AccountStatus;
import com.pacopix.pacopix_app.enums.UserStatus;
import com.pacopix.pacopix_app.repository.AccountRepository;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final PixKeyRepository pixKeyRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PixKeyService pixKeyService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       PixKeyRepository pixKeyRepository,
                       AccountRepository accountRepository,
                       PixKeyService pixKeyService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.pixKeyRepository = pixKeyRepository;
        this.accountRepository = accountRepository;
        this.pixKeyService = pixKeyService;
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (request.password() == null || !request.password().equals(request.passwordConfirmation())) {
            throw new IllegalArgumentException("As senhas não coincidem.");
        }
        if (!pixKeyService.validationKey(request.email())) {
            throw new IllegalArgumentException("Email inválido.");
        }
        if (!pixKeyService.validationKey(request.cpf())) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        if (request.phone() == null || !request.phone().matches("^\\+[1-9]\\d{7,14}$")) {
            throw new IllegalArgumentException("Telefone inválido. Use o formato internacional, como +5511999999999.");
        }
        String cpf = request.cpf().replaceAll("\\D", "");
        if (userRepository.existsByCpf(cpf)) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }
        if(userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email já cadastrado.");
        }
        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(
                request.name(),
                request.email(),
                cpf,
                passwordHash,
                request.phone()
        );

        User savedUser = userRepository.save(user);

        return UserResponse.fromEntity(savedUser);

    }

    public void dellUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Usuário não encontrado.");
        }
        userRepository.deleteById(id);
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        if(userRepository.findByEmail(request.email())
                .filter(existingUser -> !existingUser.getId().equals(id))
                .isPresent()) {
            throw new IllegalArgumentException("Email já existe");
        }

        user.setName(request.name());
        user.setEmail(request.email());
        if (request.phone() != null && !request.phone().isBlank()) {
            if (!request.phone().matches("^\\+[1-9]\\d{7,14}$")) {
                throw new IllegalArgumentException("Telefone inválido. Use o formato internacional, como +5511999999999.");
            }
            user.setPhone(request.phone());
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        User updatedUser = userRepository.save(user);

        return UserResponse.fromEntity(updatedUser);

    }

    public UserResponse findByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado."));

        return UserResponse.fromEntity(user);
    }

    @Transactional
    public void deactivateUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        user.setStatus(UserStatus.INACTIVE);

        userRepository.save(user);
    }

    @Transactional
    public void closeUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado"));

        List<Account> accounts =
                accountRepository.findByUser(user);

        for (Account account : accounts) {
            pixKeyRepository.deleteByAccount(account);

            account.setStatus(AccountStatus.CLOSED);
        }

        accountRepository.saveAll(accounts);

        user.setStatus(UserStatus.INACTIVE);

        userRepository.save(user);
    }
}
