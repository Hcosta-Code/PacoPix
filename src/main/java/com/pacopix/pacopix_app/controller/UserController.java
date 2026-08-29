package com.pacopix.pacopix_app.controller;

import com.pacopix.pacopix_app.dto.user.CreateUserRequest;
import com.pacopix.pacopix_app.dto.user.UserResponse;
import com.pacopix.pacopix_app.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(
            @RequestBody CreateUserRequest request
    ) {

        return userService.createUser(request);
    }

}
