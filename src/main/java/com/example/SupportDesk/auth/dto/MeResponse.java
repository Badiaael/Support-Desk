package com.example.SupportDesk.auth.dto;

import com.example.SupportDesk.auth.Role;

public record MeResponse(String username, Role role, Long clientId, String clientName) {}