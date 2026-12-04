package com.example.SupportDesk.report;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.client.ClientRepository;
import com.example.SupportDesk.report.dto.MonthlyReportResponse;
import com.example.SupportDesk.shared.error.BusinessValidationException;
import com.example.SupportDesk.shared.error.NotFoundException;
import com.example.SupportDesk.ticket.Ticket;
import com.example.SupportDesk.ticket.TicketRepository;

@Service
public class ReportService {

    private final ClientRepository clientRepository;
    private final TicketRepository ticketRepository;

    public ReportService(ClientRepository clientRepository, TicketRepository ticketRepository) {
        this.clientRepository = clientRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public MonthlyReportResponse monthly(Long clientId, String monthText) {
        YearMonth month = parseMonth(monthText);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Client introuvable : " + clientId));

        Instant from = month.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = month.plusMonths(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<Ticket> tickets = ticketRepository
                .findByClientIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(clientId, from, to);

        return MonthlyReportCalculator.build(client, month, tickets);
    }

    private YearMonth parseMonth(String text) {
        try {
            return YearMonth.parse(text);
        } catch (DateTimeParseException e) {
            throw new BusinessValidationException(
                    "month", "Le mois doit avoir le format AAAA-MM, par exemple 2026-11");
        }
    }
}