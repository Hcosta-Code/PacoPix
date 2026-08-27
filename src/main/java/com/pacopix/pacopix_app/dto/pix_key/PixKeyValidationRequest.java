package com.pacopix.pacopix_app.dto.pix_key;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PixKeyValidationRequest {
    
    @NotBlank
    private String chave;

}
