package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.pix.PixTransferRequest;
import com.pacopix.pacopix_app.service.AccountService;
import com.pacopix.pacopix_app.service.PixService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/pix")
public class PixController {

    private final PixService pixService;
    private final AccountService accountService;

    public PixController(
            PixService pixService,
            AccountService accountService) {

        this.pixService = pixService;
        this.accountService = accountService;
    }

    @PostMapping("/keys/random/{accountId}")
    public String generateRandomKey(
            @PathVariable Long accountId) {

        pixService.generateRandomKey(accountId);

        return "redirect:/dashboard?accountId=" + accountId;
    }

    @PostMapping("/transfer")
    public String transfer(
            PixTransferRequest request,
            Model model) {

        try {

            pixService.transferPix(
                    request.getSourceAccountId(),
                    request.getDestinationKey(),
                    request.getAmount()
            );

            return "redirect:/dashboard?accountId="
                    + request.getSourceAccountId();

        } catch (RuntimeException e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            model.addAttribute(
                    "selectedAccount",
                    accountService.findById(
                            request.getSourceAccountId()
                    )
            );

            return "pix/transfer";
        }
    }
}