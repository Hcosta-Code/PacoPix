package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.entity.Account;
import com.pacopix.pacopix_app.entity.PixKey;
import com.pacopix.pacopix_app.enums.PixKeyType;
import com.pacopix.pacopix_app.repository.PixKeyRepository;
import com.pacopix.pacopix_app.service.AccountService;
import com.pacopix.pacopix_app.service.ContactService;
import com.pacopix.pacopix_app.service.UserService;
import com.pacopix.pacopix_app.dto.user.CreateUserRequest;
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

    private final AccountService accountService;
    private final PixKeyRepository pixKeyRepository;
    private final ContactService contactService;

    public PageController(
            AccountService accountService,
            PixKeyRepository pixKeyRepository,
            ContactService contactService) {

        this.accountService = accountService;
        this.pixKeyRepository = pixKeyRepository;
        this.contactService = contactService;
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

        return "user/login";
    }

    @GetMapping("/register")
    public String register(Authentication authentication, Model model) {

        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            return "redirect:/dashboard";
        }

        model.addAttribute("request", new CreateUserRequest("", "", "", "", "", ""));
        return "user/register";
    }

    @GetMapping("/create-account")
    public String create_account() {
        return "account/create";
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

    @GetMapping("/pix")
    public String pix(
            @RequestParam Long accountId,
            Model model) {

        Account account = accountService.findMyAccount(accountId);

        model.addAttribute("selectedAccount", account);

        return "pix/pix";
    }

    @GetMapping("/pix/transfer")
    public String transferPage(
            @RequestParam Long accountId,
            Model model) {

        Account account = accountService.findMyAccount(accountId);

        model.addAttribute("selectedAccount", account);
        model.addAttribute("contacts", contactService.listarContatosPorConta(accountId));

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
