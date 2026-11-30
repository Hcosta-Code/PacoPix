package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.pix.PixTransactionResponse;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.entity.PixTransaction;
import com.pacopix.pacopix_app.enums.AccountStatus;
import com.pacopix.pacopix_app.enums.TransactionStatus;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import com.pacopix.pacopix_app.service.AccountService;
import com.pacopix.pacopix_app.service.ContactService;
import com.pacopix.pacopix_app.service.PixService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/pix")
public class PixController {

    private final PixService pixService;
    private final AccountService accountService;
    private final NotificationRepository notificationRepository;
    private final ContactService contactService;

    public PixController(PixService pixService,
                         AccountService accountService,
                         NotificationRepository notificationRepository,
                         ContactService contactService) {
        this.pixService = pixService;
        this.accountService = accountService;
        this.notificationRepository = notificationRepository;
        this.contactService = contactService;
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
            @RequestParam BigDecimal amount,
            @RequestParam String transactionPin,
            @RequestParam(required = false, defaultValue = "false") boolean saveAsContact,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) String locationDescription,
            RedirectAttributes redirectAttributes) {

        try {
            if (!accountService.verifyTransactionPin(sourceAccountId, transactionPin)) {
                throw new RuntimeException("PIN de transação inválido.");
            }

            PixTransaction transaction = pixService.transferPix(
                    sourceAccountId,
                    destinationKey,
                    amount,
                    latitude,
                    longitude,
                    locationDescription
            );

            if (saveAsContact) {
                try {
                    Account sourceAccount = accountService.findMyAccount(sourceAccountId);
                    contactService.salvarContatoPorChave(sourceAccount, destinationKey);
                } catch (RuntimeException ignored) {
                }
            }

            if (transaction.getStatus() == TransactionStatus.PENDING) {
                Account sourceAccount = accountService.findMyAccount(sourceAccountId);
                if (sourceAccount.getStatus() == AccountStatus.BLOCKED) {
                    redirectAttributes.addFlashAttribute(
                            "error",
                            "Transação de R$ " + amount + " mantida em análise (valor acima de R$ 14.000,00). Sua conta foi bloqueada para novas transferências."
                    );
                } else {
                    redirectAttributes.addFlashAttribute(
                            "error",
                            "Transação de R$ " + amount + " mantida pendente de aprovação (valor acima de R$ 10.000,00)."
                    );
                }
            } else {
                redirectAttributes.addFlashAttribute("success", "PIX realizado com sucesso.");
            }

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/transaction/list?accountId=" + sourceAccountId;
    }

    @PostMapping("/transaction/{id}/unblock-account")
    public String unblockAccount(
            @PathVariable Long id,
            @RequestParam Long accountId,
            RedirectAttributes redirectAttributes) {

        try {
            pixService.desbloquearContaPorTransacao(id, accountId);
            redirectAttributes.addFlashAttribute("success", "Conta desbloqueada com sucesso. A transação continua pendente.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/transaction/list?accountId=" + accountId;
    }

    @PostMapping("/transaction/{id}/approve")
    public String approveTransaction(
            @PathVariable Long id,
            @RequestParam Long accountId,
            @RequestParam String pin,
            RedirectAttributes redirectAttributes) {

        try {
            pixService.aprovarTransacaoPendente(id, accountId, pin);
            redirectAttributes.addFlashAttribute("success", "Transação aprovada e concluída com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/transaction/list?accountId=" + accountId;
    }

    @PostMapping("/contacts/save")
    public String saveContact(
            @RequestParam Long accountId,
            @RequestParam String pixKeyValue,
            RedirectAttributes redirectAttributes) {

        try {
            Account account = accountService.findMyAccount(accountId);
            contactService.salvarContatoPorChave(account, pixKeyValue);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Contato salvo com sucesso."
            );
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pix/transaction/list?accountId=" + accountId;
    }

    @PostMapping("/contacts/{id}/delete")
    public String deleteContact(
            @PathVariable Long id,
            @RequestParam Long accountId,
            RedirectAttributes redirectAttributes) {

        try {
            contactService.deletarContato(id, accountId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Contato removido com sucesso."
            );
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/pix/transaction/list?accountId=" + accountId;
    }

    @PostMapping("/transaction/{id}/cancel")
    public String cancelTransaction(
            @PathVariable Long id,
            @RequestParam Long accountId,
            RedirectAttributes redirectAttributes) {

        try {
            pixService.cancelTransaction(id, accountId);
            redirectAttributes.addFlashAttribute("success", "Transação cancelada com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/transaction/list?accountId=" + accountId;
    }

    @PostMapping("/transaction/{id}/refund")
    public String refundTransaction(
            @PathVariable Long id,
            @RequestParam Long accountId,
            RedirectAttributes redirectAttributes) {

        try {
            pixService.estornarTransacao(id, accountId);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Transação estornada com sucesso."
            );
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/transaction/list?accountId=" + accountId;
    }

    @GetMapping("/transaction/list")
    public String listTransactions(
            @RequestParam Long accountId,
            Model model) {

        Account account = accountService.findMyAccount(accountId);
        model.addAttribute("account", account);
        model.addAttribute("transactions", pixService.listTransactionsByAccount(accountId));
        model.addAttribute("notifications", notificationRepository.findByAccountIdOrderByCreatedAtDesc(accountId));
        model.addAttribute("contacts", contactService.listarContatosPorConta(accountId));

        return "pix/transactions";
    }

    @GetMapping("/report")
    public String transactionReport(
            @RequestParam Long accountId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Model model) {

        Account account = accountService.findMyAccount(accountId);
        model.addAttribute("account", account);

        if (startDate != null && endDate != null) {
            model.addAttribute("report", pixService.generateTransactionReport(accountId, startDate, endDate));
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

        List<PixTransactionResponse> transacoesFiltradas = pixService.filtrarTransacoesPorData(dataInicio, dataFim);
        model.addAttribute("transactions", transacoesFiltradas);
        model.addAttribute("notifications", notificationRepository.findByAccountIdOrderByCreatedAtDesc(accountId));
        model.addAttribute("contacts", contactService.listarContatosPorConta(accountId));

        return "pix/transactions";
    }
}
