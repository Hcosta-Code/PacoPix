package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.enums.PixKeyType;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.service.AccountService;
import com.pacopix.pacopix_app.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class PageController {

    private final UserService userService;
    private final AccountService accountService;
    private final PixKeyRepository pixKeyRepository;

    public PageController(
            UserService userService,
            AccountService accountService,
            PixKeyRepository pixKeyRepository) {

        this.userService = userService;
        this.accountService = accountService;
        this.pixKeyRepository = pixKeyRepository;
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

    @GetMapping("/accounts")
    public String accounts(Model model) {

        List<Account> accounts = accountService.findMyAccounts();

        model.addAttribute("accounts", accounts);

        return "account/accounts";
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(required = false) Long accountId,
            Model model) {

        List<Account> accounts = accountService.findMyAccounts();

        model.addAttribute("accounts", accounts);

        if (accounts.isEmpty()) {
            return "dashboard";
        }

        Account selectedAccount;

        if (accountId == null) {
            selectedAccount = accounts.get(0);
        } else {
            selectedAccount = accountService.findMyAccount(accountId);
        }

        model.addAttribute("selectedAccount", selectedAccount);

        PixKey pixKey = pixKeyRepository
                .findByAccountIdAndType(
                        selectedAccount.getId(),
                        PixKeyType.RANDOM
                )
                .orElse(null);

        model.addAttribute("pixKey", pixKey);

        return "dashboard";
    }

    @GetMapping("/pix/transfer")
    public String transferPage(
            @RequestParam Long accountId,
            Model model) {

        Account account = accountService.findMyAccount(accountId);

        model.addAttribute("selectedAccount", account);

        return "pix/transfer";
    }

    @GetMapping("/pix/keys")
    public String keys(
            @RequestParam Long accountId,
            Model model) {

        Account account = accountService.findMyAccount(accountId);

        List<PixKey> pixKeys =
                pixKeyRepository.findByAccountId(accountId);

        model.addAttribute("selectedAccount", account);
        model.addAttribute("pixKeys", pixKeys);

        return "pix/keys";
    }
}