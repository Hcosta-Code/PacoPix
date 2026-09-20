package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.service.PixService;
import org.springframework.web.bind.annotation.*;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.dto.pix.PixTransferRequest;
import com.pacopix.pacopix_app.service.AccountService;
import org.springframework.ui.Model;

import org.springframework.stereotype.Controller;

@Controller
@RequestMapping("/pix")
public class PixController {
    private final PixService pixService;
    private final AccountService accountService;

    public PixController(PixService pixService, AccountService accountService){
        this.pixService = pixService;
        this.accountService = accountService;
    }

    @PostMapping("/keys/random/{accountId}")
    @ResponseBody
    public PixKey generateRandomKey(@PathVariable Long accountId){
        return pixService.generateRandomKey(accountId);
    }

    @PostMapping("/transfer")
    @ResponseBody
    public PixTransaction transfer(@RequestBody PixTransferRequest request ){
        return pixService.transferPix(
                request.getSourceAccountId(),
                request.getDestinationKey(),
                request.getAmount()
        );
    }

    @GetMapping("/transactions/account/{accountId}")
    public String listTransactions(@PathVariable Long accountId, Model model) {
        Account account = accountService.findMyAccount(accountId);

        model.addAttribute("account", account);
        model.addAttribute(
                "transactions",
                pixService.listTransactionsByAccount(accountId)
        );

        return "pix/transactions";
    }
}
