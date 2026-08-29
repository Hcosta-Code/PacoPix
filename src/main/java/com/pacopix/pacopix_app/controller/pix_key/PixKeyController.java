package com.pacopix.pacopix_app.controller.pix_key;
import com.pacopix.pacopix_app.dto.pix_key.PixKeyValidationResponse;
import com.pacopix.pacopix_app.service.pix_key.PixKeyService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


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