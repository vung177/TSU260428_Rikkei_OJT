package com.example.tsu260428_rikkei_ojt.security;

import com.example.tsu260428_rikkei_ojt.model.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Collection;
import java.util.stream.Collectors;

@Getter @AllArgsConstructor
public class UserDetailsImpl implements UserDetails {
    private final Long userId;
    private final String username;
    private final String email;
    private final String fullname;
    private final String password;
    private final boolean active;
    private final boolean deleted;
    private final Collection<? extends GrantedAuthority> authorities;
    private final Instant passwordChangedAt;

    public static UserDetailsImpl build(User user) {
        Collection<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getRoleName().name()))
                .collect(Collectors.toSet());

        return new UserDetailsImpl(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullname(),
                user.getPassword(),
                Boolean.TRUE.equals(user.getStatus()),
                Boolean.TRUE.equals(user.getIsDeleted()),
                authorities,
                user.getPasswordChangedAt()

        );
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return !deleted;
    }
}
