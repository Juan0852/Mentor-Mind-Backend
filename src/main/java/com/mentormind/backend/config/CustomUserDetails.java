package com.mentormind.backend.config;

import com.mentormind.backend.entities.user.UserEntity;
import com.mentormind.backend.entities.enums.State;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final UserEntity user;

    public CustomUserDetails(UserEntity user) {
        this.user = user;
    }

    public Long getId() {
        return user.getId();
    }

    public String getRol() {
        return user.getRol().name();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Ajustamos segun modelo de roles
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRol().name()));
    }

    @Override
    public String getPassword() {
        return user.getPassword_hash();
    }

    @Override
    public String getUsername() {
        // normalmente usamos el email como "username" lógico
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // idem bloqueos
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // idem
    }

    @Override
    public boolean isEnabled() {
        return user.getState() == State.ACTIVATED;
    }
}