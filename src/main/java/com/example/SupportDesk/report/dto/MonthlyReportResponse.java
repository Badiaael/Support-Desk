package com.example.SupportDesk.report.dto;

import java.util.Map;
import com.example.SupportDesk.ticket.Priority;

public record MonthlyReportResponse (
    Long clientId,
    String clientName,
    String month,
    int totalTickets,
    Map<Priority,Long> ticketsByPriority,
    int resolvedTickets,
    Double resolvedWithinDeadlinePercent,
    Double averageResolutionHours
){}
