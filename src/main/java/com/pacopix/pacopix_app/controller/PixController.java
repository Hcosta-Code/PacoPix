package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.service.PixService;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;
import com.pacopix.pacopix_app.dto.pix.PixTransactionResponse;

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

    @GetMapping("/transaction/list")
    public String listTransactions(@RequestParam Long accountId, Model model) {
        Account account = accountService.findMyAccount(accountId);

        model.addAttribute("account", account);
        model.addAttribute(
                "transactions",
                pixService.listTransactionsByAccount(accountId)
        );

        return "pix/transactions";
    }

    @GetMapping("/filtrar")
    public String filtrarPorData(
            @RequestParam Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            Model model) {

        Account account = accountService.findMyAccount(accountId);
        model.addAttribute("account", account);

        List<PixTransactionResponse> transacoesFiltradas = pixService.filtrarTransacoesPorData(dataInicio, dataFim);

        model.addAttribute("transactions", transacoesFiltradas);

        return "pix/transactions";
    }
}
