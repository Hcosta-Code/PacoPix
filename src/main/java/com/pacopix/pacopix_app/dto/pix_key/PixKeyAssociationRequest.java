package com.pacopix.pacopix_app.dto.pix_key;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PixKeyAssociationRequest {

    @NotBlank
    private String chave;

    @NotNull
    private Long contaId;
}
