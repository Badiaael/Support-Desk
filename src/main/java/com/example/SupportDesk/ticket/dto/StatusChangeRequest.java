package com.example.SupportDesk.ticket.dto;

import com.example.SupportDesk.ticket.Status;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(
    @NotNull (message="the status is required ")
    Status status
) {}
