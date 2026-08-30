package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.service.PixService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.pacopix.pacopix_app.entity.PixKey;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/pix")
public class PixController {
    private final PixService pixService;

    public PixController(PixService pixService){
        this.pixService = pixService;
    }

    @PostMapping("/keys/random/{accountId}")

    public PixKey generateRandomKey(@PathVariable Long accountId){
        return pixService.generateRandomKey(accountId);
    }


}


