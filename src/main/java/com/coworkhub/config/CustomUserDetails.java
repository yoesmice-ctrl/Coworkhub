package com.coworkhub.config;

import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.enums.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Long userId;
    private final String username;
    private final String password;
    private final Role role;
    private final Long memberId;

    public CustomUserDetails(UserAccount account) {
        this.userId = account.getId();
        this.username = account.getUsername();
        this.password = account.getPassword();
        this.role = account.getRole();
        this.memberId = account.getMember() != null ? account.getMember().getId() : null;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
