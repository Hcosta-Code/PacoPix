package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.pix_key.PixKeyAssociationRequest;
import com.pacopix.pacopix_app.dto.pix_key.PixKeyValidationRequest;
import com.pacopix.pacopix_app.dto.pix_key.PixKeyValidationResponse;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.service.PixKeyService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

@Controller
@RequiredArgsConstructor
@RequestMapping("/pix-keys")
public class PixKeyController {

    private final PixKeyService pixKeyService;

    @PostMapping("/validate")
    public PixKeyValidationResponse validarChave(@RequestBody PixKeyValidationRequest request) {
        boolean result = pixKeyService.validationKey(request.getKey());

        return new PixKeyValidationResponse(result);
    }

    @PostMapping("/associate")
    public ResponseEntity<PixKey> associarChave(
            @Valid @RequestBody PixKeyAssociationRequest request) {

        PixKey pixKey = pixKeyService.associarChave(
                request.getChave(),
                request.getContaId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(pixKey);
    }
}