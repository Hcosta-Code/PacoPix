package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.service.PixService;
import org.springframework.web.bind.annotation.*;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.dto.pix.PixTransactionResponse;
import com.pacopix.pacopix_app.dto.pix.PixTransferRequest;
import java.util.List;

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

    @PostMapping("/transfer")

    public PixTransaction transfer(@RequestBody PixTransferRequest request ){
        return pixService.transferPix(
                request.getSourceAccountId(),
                request.getDestinationKey(),
                request.getAmount()
        );
    }

    @GetMapping ("/transactions/account/{accountId}")
    public List<PixTransactionResponse> listTransaction(@PathVariable Long accountId) {
        return pixService.listTransactionsByAccount(accountId);
    }
}
