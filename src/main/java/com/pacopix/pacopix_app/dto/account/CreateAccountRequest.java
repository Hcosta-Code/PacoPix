package com.pacopix.pacopix_app.dto.account;

public record CreateAccountRequest(
        String pin,
        String pinConfirm
) {
}
