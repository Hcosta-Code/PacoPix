package com.pacopix.pacopix_app.controller;


import com.pacopix.pacopix_app.dto.account.CreateAccountRequest;
import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AccountController {

    private final AccountService accountService;

    public AccountController(@Valid @ModelAttribute AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/create-account")
    public String createAccount(@RequestBody CreateAccountRequest request) {
        Account created = accountService.createAccount(request);
        return "redirect:/dashboard";
    }
}