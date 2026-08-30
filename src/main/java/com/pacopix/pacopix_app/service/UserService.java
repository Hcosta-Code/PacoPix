package com.pacopix.pacopix_app.service;

import com.pacopix.pacopix_app.dto.user.CreateUserRequest;
import com.pacopix.pacopix_app.dto.user.UserResponse;
import com.pacopix.pacopix_app.entity.User;
import com.pacopix.pacopix_app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createUser(CreateUserRequest request) {
        if(userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }
        String passwordHash = passwordEncoder.encode(request.password());
        User user = new User(
                request.name(),
                request.email(),
                request.cpf(),
                passwordHash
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
}
