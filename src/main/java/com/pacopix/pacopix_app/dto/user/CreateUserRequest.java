package com.pacopix.pacopix_app.dto.user;

public record CreateUserRequest (
        String name,
        String email,
        String cpf,
        String password,
        String passwordConfirmation,
        String phone
){

}
