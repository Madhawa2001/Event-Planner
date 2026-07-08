package com.eventplanner.auth;

public interface TokenVerifier {

    TokenResult verify(String token);
}
