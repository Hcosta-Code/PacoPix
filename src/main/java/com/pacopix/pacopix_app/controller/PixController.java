package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.pix.PixTransferRequest;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.service.PixService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/pix")
public class PixController {

    private final PixService pixService;

    public PixController(PixService pixService) {
        this.pixService = pixService;
    }

    @PostMapping("/keys/random/{accountId}")
    public String generateRandomKey(
            @PathVariable Long accountId) {

        pixService.generateRandomKey(accountId);

        return "redirect:/dashboard?accountId=" + accountId;
    }
    
    @PostMapping("/transfer")
    public String transfer(PixTransferRequest request) {

        pixService.transferPix(
                request.getSourceAccountId(),
                request.getDestinationKey(),
                request.getAmount()
        );

        return "redirect:/dashboard?accountId=" + request.getSourceAccountId();
    }


}