package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.user.UpdateUserRequest;
import com.pacopix.pacopix_app.dto.user.UserResponse;
import com.pacopix.pacopix_app.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile/edit")
    public String editProfile(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        UserResponse user = userService.findByEmail(email);

        model.addAttribute("user", user);

        return "profile-edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(
            Authentication authentication,
            @ModelAttribute UpdateUserRequest request) {

        String email = authentication.getName();

        UserResponse user = userService.findByEmail(email);

        userService.updateUser(user.id(), request);

        return "redirect:/dashboard";
    }
}