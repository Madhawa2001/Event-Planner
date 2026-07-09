package com.eventplanner.auth;

import com.eventplanner.security.CurrentUserPrincipal;
import com.eventplanner.user.UserService;
import com.eventplanner.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/sync-user")
    public UserResponse syncUser(@AuthenticationPrincipal CurrentUserPrincipal principal) {
        return UserResponse.from(userService.syncUser(principal.token()));
    }
}
