package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.user.CreateUserRequest;
import com.pacopix.pacopix_app.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegisterController {

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute CreateUserRequest request,
            BindingResult result
    ) {

        if (result.hasErrors()) {
            return "register";
        }

        userService.createUser(request);

        return "redirect:/login";
    }
}