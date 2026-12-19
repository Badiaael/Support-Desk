package com.example.SupportDesk.admin.dto;

import java.time.Instant;

import com.example.SupportDesk.auth.AppUser;
import com.example.SupportDesk.auth.Role;

public record UserResponse(Long id, String username, Role role, Long clientId, String clientName, boolean enabled, Instant createdAt) {

    public static UserResponse from(AppUser user, String clientName) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole(),
                user.getClientId(), clientName, user.isEnabled(), user.getCreatedAt());
    }
}