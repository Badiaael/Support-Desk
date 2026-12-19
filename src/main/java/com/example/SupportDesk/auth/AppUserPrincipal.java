package com.example.SupportDesk.auth;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class AppUserPrincipal extends User {

    private final Role role;
    private final Long clientId;

    public AppUserPrincipal(AppUser user) {
        super(user.getUsername(), user.getPasswordHash(), user.isEnabled(),
                true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        this.role = user.getRole();
        this.clientId = user.getClientId();
    }

    public Role getRole() { return role; }
    public Long getClientId() { return clientId; }

    public Actor toActor() {
        return new Actor(getUsername(), role, clientId);
    }
}