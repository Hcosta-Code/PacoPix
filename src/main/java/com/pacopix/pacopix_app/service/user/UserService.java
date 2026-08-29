package com.pacopix.pacopix_app.service.user;

import com.pacopix.pacopix_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}