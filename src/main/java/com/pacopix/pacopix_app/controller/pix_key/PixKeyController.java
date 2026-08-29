package com.pacopix.pacopix_app.controller.pix_key;
import com.pacopix.pacopix_app.dto.pix_key.PixKeyValidationResponse;
import com.pacopix.pacopix_app.service.pix_key.PixKeyService;
import com.pacopix.pacopix_app.service.user.UserService;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;


import com.pacopix.pacopix_app.dto.pix_key.PixKeyValidationRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/pix-keys")
public class PixKeyController {
    private final PixKeyService pixKeyService;

    @PostMapping("/validate")
    public PixKeyValidationResponse validarChave(@RequestBody PixKeyValidationRequest request) {
        boolean resultado = pixKeyService.validarChave(request.getChave());

        return new PixKeyValidationResponse(resultado);
    }
}