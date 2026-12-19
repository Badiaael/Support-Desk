package com.example.SupportDesk.admin.dto;

import jakarta.validation.constraints.NotNull;

public record EnabledRequest(@NotNull(message = "La valeur est obligatoire") Boolean enabled) {}