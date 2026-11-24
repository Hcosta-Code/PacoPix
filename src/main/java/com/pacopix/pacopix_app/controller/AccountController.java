package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.account.CreateAccountRequest;
import com.pacopix.pacopix_app.dto.account.UpdateAccountRequest;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.service.AccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/create-account")
    public String createAccount(@ModelAttribute CreateAccountRequest request) {
        accountService.createAccount(request);
        return "redirect:/dashboard";
    }

    @GetMapping("/accounts/{id}/edit")
    public String editAccount(@PathVariable Long id, Model model) {
        Account account = accountService.findMyAccount(id);

        model.addAttribute("account", account);

        return "account/update";
    }

    @PostMapping("/accounts/{id}/edit")
    public String updateAccount(@PathVariable Long id, @ModelAttribute UpdateAccountRequest request) {
        accountService.updateAccount(id, request);

        return "redirect:/dashboard";
    }

    @PostMapping("/accounts/{id}/daily-limit")
    public String updateDailyLimit(
            @PathVariable Long id,
            @RequestParam BigDecimal dailyPixLimit,
            RedirectAttributes redirectAttributes) {
        try {
            accountService.updateDailyPixLimit(id, dailyPixLimit);
            redirectAttributes.addFlashAttribute("success", "Limite diário atualizado com sucesso.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/accounts/" + id + "/edit";
    }

    @PostMapping("/accounts/{id}/close")
    public String closeAccount(@PathVariable Long id) {
        accountService.closeAccount(id);
        return "redirect:/accounts";
    }
}
