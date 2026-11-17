package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.repository.NotificationRepository;
import com.pacopix.pacopix_app.service.AccountService;
import com.pacopix.pacopix_app.service.ContactService;
import com.pacopix.pacopix_app.service.PixScheduledService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/pix/scheduled")
public class PixScheduledController {

    private final PixScheduledService scheduledService;
    private final AccountService accountService;
    private final ContactService contactService;
    private final NotificationRepository notificationRepository;

    public PixScheduledController(
            PixScheduledService scheduledService,
            AccountService accountService,
            ContactService contactService,
            NotificationRepository notificationRepository) {
        this.scheduledService = scheduledService;
        this.accountService = accountService;
        this.contactService = contactService;
        this.notificationRepository = notificationRepository;
    }

    @GetMapping
    public String viewScheduled(
            @RequestParam Long accountId,
            Model model) {

        Account account = accountService.findMyAccount(accountId);
        model.addAttribute("account", account);
        model.addAttribute("scheduledList", scheduledService.listScheduledByAccount(accountId));
        model.addAttribute("contacts", contactService.listarContatosPorConta(accountId));
        model.addAttribute("notifications", notificationRepository.findByAccountIdOrderByCreatedAtDesc(accountId));

        return "pix/scheduled";
    }

    @PostMapping
    public String createSchedule(
            @RequestParam Long sourceAccountId,
            @RequestParam String destinationKey,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String description,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime scheduledDateTime,
            @RequestParam String transactionPin,
            RedirectAttributes redirectAttributes) {

        try {
            if (!accountService.verifyTransactionPin(sourceAccountId, transactionPin)) {
                throw new RuntimeException("PIN de transação inválido.");
            }

            scheduledService.schedulePix(
                    sourceAccountId,
                    destinationKey,
                    amount,
                    description,
                    scheduledDateTime
            );

            redirectAttributes.addFlashAttribute("success", "PIX agendado com sucesso!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/scheduled?accountId=" + sourceAccountId;
    }

    @PostMapping("/{id}/cancel")
    public String cancelSchedule(
            @PathVariable Long id,
            @RequestParam Long accountId,
            RedirectAttributes redirectAttributes) {

        try {
            scheduledService.cancelScheduledPix(id, accountId);
            redirectAttributes.addFlashAttribute("success", "Agendamento cancelado com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/pix/scheduled?accountId=" + accountId;
    }
}
