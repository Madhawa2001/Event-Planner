package com.eventplanner.user;

import com.eventplanner.auth.TokenResult;
import com.eventplanner.common.api.NotFoundException;
import com.eventplanner.user.dto.UpdateUserRequest;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User syncUser(TokenResult token) {
        return userRepository.findByFirebaseUid(token.uid())
                .map(user -> updateFromToken(user, token))
                .orElseGet(() -> userRepository.save(new User(
                        token.uid(),
                        token.name(),
                        token.email(),
                        token.phone(),
                        token.pictureUrl()
                )));
    }

    @Transactional(readOnly = true)
    public User getRequiredUser(String firebaseUid) {
        return userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new NotFoundException("User has not been synced"));
    }

    @Transactional
    public User updateProfile(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (request.name() != null) {
            user.setName(request.name());
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        if (request.profileImageUrl() != null) {
            user.setProfileImageUrl(request.profileImageUrl());
        }

        return user;
    }

    private User updateFromToken(User user, TokenResult token) {
        if (StringUtils.hasText(token.name())) {
            user.setName(token.name());
        }
        if (StringUtils.hasText(token.email())) {
            user.setEmail(token.email());
        }
        if (StringUtils.hasText(token.phone())) {
            user.setPhone(token.phone());
        }
        if (StringUtils.hasText(token.pictureUrl())) {
            user.setProfileImageUrl(token.pictureUrl());
        }
        return user;
    }
}
