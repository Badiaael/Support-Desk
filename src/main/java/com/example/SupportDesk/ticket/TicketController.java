package com.example.SupportDesk.ticket;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.SupportDesk.ticket.dto.TicketCreateRequest;
import com.example.SupportDesk.ticket.dto.TicketDetailResponse;
import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;
    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDetailResponse create(@Valid @RequestBody TicketCreateRequest request) {
        return ticketService.create(request);
    }

}
