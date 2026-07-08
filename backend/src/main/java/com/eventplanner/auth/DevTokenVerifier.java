package com.eventplanner.auth;

import java.util.Set;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@ConditionalOnProperty(prefix = "app.security.firebase", name = "enabled", havingValue = "false", matchIfMissing = true)
public class DevTokenVerifier implements TokenVerifier {

    @Override
    public TokenResult verify(String token) {
        if (!StringUtils.hasText(token)) {
            throw new BadCredentialsException("Missing bearer token");
        }

        String uid = token.trim();
        String normalizedUid = uid.replaceAll("[^A-Za-z0-9._-]", "-");

        return new TokenResult(
                normalizedUid,
                normalizedUid + "@example.local",
                normalizedUid,
                null,
                null,
                Set.of("USER")
        );
    }
}
