package com.pacopix.pacopix_app.dto.user;

import com.pacopix.pacopix_app.entity.User;

public record UserResponse (
        Long id,
        String name,
        String email,
        String phone
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone()
        );
    }
}
