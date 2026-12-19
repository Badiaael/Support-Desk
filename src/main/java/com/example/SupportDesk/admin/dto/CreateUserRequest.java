package com.example.SupportDesk.admin.dto;

import com.example.SupportDesk.auth.Role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "L'identifiant est obligatoire")
        @Size(min = 3, max = 50, message = "L'identifiant doit contenir entre 3 et 50 caractères")
        String username,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 12, max = 72, message = "Le mot de passe doit contenir entre 12 et 72 caractères")
        String password,

        @NotNull(message = "Le rôle est obligatoire")
        Role role,

        Long clientId
) {}