package com.eventplanner.auth;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import java.util.HashSet;
import java.util.Set;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "app.security.firebase", name = "enabled", havingValue = "true")
public class FirebaseTokenVerifier implements TokenVerifier {

    private final FirebaseAuth firebaseAuth;

    public FirebaseTokenVerifier(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    @Override
    public TokenResult verify(String token) {
        try {
            FirebaseToken decoded = firebaseAuth.verifyIdToken(token);
            Set<String> roles = new HashSet<>();
            roles.add("USER");
            Object adminClaim = decoded.getClaims().get("admin");
            if (Boolean.TRUE.equals(adminClaim)) {
                roles.add("ADMIN");
            }

            return new TokenResult(
                    decoded.getUid(),
                    decoded.getEmail(),
                    decoded.getName(),
                    decoded.getPicture(),
                    null,
                    roles
            );
        } catch (FirebaseAuthException exception) {
            throw new BadCredentialsException("Invalid Firebase token", exception);
        }
    }
}
