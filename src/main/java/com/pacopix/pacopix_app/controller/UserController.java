package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.user.CreateUserRequest;
import com.pacopix.pacopix_app.dto.user.UpdateUserRequest;
import com.pacopix.pacopix_app.dto.user.UserResponse;
import com.pacopix.pacopix_app.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute CreateUserRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes
    ) {

        if (result.hasErrors()) {
            return "user/register";
        }

        try {
            userService.createUser(request);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }

        return "redirect:/login";
    }

    @GetMapping("/profile/edit")
    public String editProfile(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        UserResponse user = userService.findByEmail(email);

        model.addAttribute("user", user);

        return "user/profile-edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(
            Authentication authentication,
            @ModelAttribute UpdateUserRequest request,
            RedirectAttributes redirectAttributes) {

        String email = authentication.getName();

        UserResponse user = userService.findByEmail(email);

        try {
            userService.updateUser(user.id(), request);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/profile/edit";
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/profile/close")
    public String closeProfile(Authentication authentication) {

        userService.closeUser(authentication.getName());

        return "redirect:/login";
    }

}
