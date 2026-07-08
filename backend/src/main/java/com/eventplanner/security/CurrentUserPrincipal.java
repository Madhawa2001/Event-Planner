package com.eventplanner.security;

import com.eventplanner.auth.TokenResult;
import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CurrentUserPrincipal implements UserDetails {

    private final TokenResult token;
    private final Collection<? extends GrantedAuthority> authorities;

    public CurrentUserPrincipal(TokenResult token, Collection<? extends GrantedAuthority> authorities) {
        this.token = token;
        this.authorities = authorities;
    }

    public TokenResult token() {
        return token;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return token.uid();
    }
}
