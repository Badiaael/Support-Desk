package com.example.SupportDesk.auth;

public record Actor(String username, Role role, Long clientId) {

    public boolean isClient() {
        return role == Role.CLIENT;
    }

    public boolean isStaff() {
        return role == Role.TECHNICIAN || role == Role.ADMIN;
    }
}