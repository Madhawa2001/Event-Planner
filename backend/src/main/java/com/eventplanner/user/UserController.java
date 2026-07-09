package com.eventplanner.user;

import com.eventplanner.security.CurrentUserPrincipal;
import com.eventplanner.user.dto.UpdateUserRequest;
import com.eventplanner.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal CurrentUserPrincipal principal) {
        return UserResponse.from(userService.getRequiredUser(principal.getUsername()));
    }

    @PutMapping("/me")
    public UserResponse updateMe(
            @AuthenticationPrincipal CurrentUserPrincipal principal,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        User user = userService.getRequiredUser(principal.getUsername());
        return UserResponse.from(userService.updateProfile(user.getId(), request));
    }
}
