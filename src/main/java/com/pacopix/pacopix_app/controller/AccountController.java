package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.account.CreateAccountRequest;
import com.pacopix.pacopix_app.dto.account.UpdateAccountRequest;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.service.AccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
        Account account = accountService.findById(id);

        model.addAttribute("account", account);

        return "account/update";
    }

    @PostMapping("/accounts/{id}/edit")
    public String updateAccount(@PathVariable Long id, @ModelAttribute UpdateAccountRequest request) {
        accountService.updateAccount(id, request);

        return "redirect:/dashboard";
    }

    @PostMapping("/accounts/{id}/close")
    public String closeAccount(@PathVariable Long id) {
        accountService.closeAccount(id);
        return "redirect:/accounts";
    }
}