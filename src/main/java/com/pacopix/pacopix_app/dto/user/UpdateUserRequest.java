package com.pacopix.pacopix_app.dto.user;

public record UpdateUserRequest(
        String name,
        String email,
        String password,
        String phone
) {
}
