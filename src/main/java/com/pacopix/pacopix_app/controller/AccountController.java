package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> dellAcont(@PathVariable Long id) {
        accountService.dellAcont(id);
        return ResponseEntity.noContent().build();
    }
}