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
import com.pacopix.pacopix_app.service.AccountService;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import org.springframework.ui.Model;
import com.pacopix.pacopix_app.service.PixService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pix")
public class PixController {

    private final PixService pixService;
    private final AccountService accountService;
    private final NotificationRepository notificationRepository;

    public PixController(PixService pixService, AccountService accountService, NotificationRepository notificationRepository){
        this.pixService = pixService;
        this.accountService = accountService;
        this.notificationRepository = notificationRepository;
    }

    @PostMapping("/keys/random/{accountId}")
    @ResponseBody
    public PixKey generateRandomKey(@PathVariable Long accountId) {
        return pixService.generateRandomKey(accountId);
    }

    @PostMapping("/transfer")
    public String transfer(
            @RequestParam Long sourceAccountId,
            @RequestParam String destinationKey,
            @RequestParam java.math.BigDecimal amount,
            RedirectAttributes redirectAttributes) {

        try {

            pixService.transferPix(
                    sourceAccountId,
                    destinationKey,
                    amount
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "PIX realizado com sucesso."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pix/transaction/list?accountId=" + sourceAccountId;
    }

    @PostMapping("/transaction/{id}/cancel")
    public String cancelTransaction(
            @PathVariable Long id,
            @RequestParam Long accountId,
            RedirectAttributes redirectAttributes) {

        try {

            pixService.cancelTransaction(id, accountId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Transação cancelada com sucesso."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pix/transaction/list?accountId=" + accountId;
    }

    @GetMapping("/transaction/list")
    public String listTransactions(
            @RequestParam Long accountId,
            Model model) {

        Account account = accountService.findMyAccount(accountId);

        model.addAttribute("account", account);

        model.addAttribute(
                "transactions",
                pixService.listTransactionsByAccount(accountId)
        );

        model.addAttribute(
                "notifications",
                notificationRepository.findByAccountIdOrderByCreatedAtDesc(accountId)
        );

        return "pix/transactions";
    }
    @GetMapping("/report")
    public String transactionReport(
            @RequestParam Long accountId,
            @RequestParam(required = false) java.time.LocalDate startDate,
            @RequestParam(required = false) java.time.LocalDate endDate,
            Model model) {

        Account account = accountService.findMyAccount(accountId);

        model.addAttribute("account", account);

        if (startDate != null && endDate != null) {
            model.addAttribute(
                    "report",
                    pixService.generateTransactionReport(
                            accountId,
                            startDate,
                            endDate
                    )
            );

            model.addAttribute("startDate", startDate);
            model.addAttribute("endDate", endDate);
        }

        return "pix/report";
    }

    @GetMapping("/filtrar")
    public String filtrarPorData(
            @RequestParam Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            Model model) {

        Account account = accountService.findMyAccount(accountId);
        model.addAttribute("account", account);

        List<PixTransactionResponse> transacoesFiltradas =
                pixService.filtrarTransacoesPorData(dataInicio, dataFim);

        model.addAttribute("transactions", transacoesFiltradas);

        return "pix/transactions";
    }
}