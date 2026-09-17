package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.service.AccountService;
import com.pacopix.pacopix_app.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {

    private final UserService userService;
    private final AccountService accountService;

    public PageController(
            UserService userService,
            AccountService accountService) {

        this.userService = userService;
        this.accountService = accountService;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            return "redirect:/dashboard";
        }

        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            return "redirect:/dashboard";
        }

        return "login";
    }

    @GetMapping("/register")
    public String register(Authentication authentication) {

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            return "redirect:/dashboard";
        }

        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/create-account")
    public String create_account() {
        return "account/create";
    }

    @GetMapping("/accounts/{id}/update")
    public String updateAccount(
            @PathVariable Long id,
            Model model) {

        Account account = accountService.findById(id);

        model.addAttribute("account", account);

        return "account/update";
    }
}