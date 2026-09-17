package com.pacopix.pacopix_app.dto.account;

public record UpdateAccountRequest(
        String pin,
        String pinConfirm
) {
}
