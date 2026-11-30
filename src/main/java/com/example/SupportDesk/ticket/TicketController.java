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
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.SupportDesk.ticket.dto.PageResponse;
import com.example.SupportDesk.ticket.dto.TicketSummaryResponse;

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

    @GetMapping
    public PageResponse<TicketSummaryResponse> list(
        @RequestParam(required = false) Status status,
        @RequestParam(required = false) Priority priority,
        @RequestParam(required = false) Long clientId,
        @RequestParam(required = false) Boolean overdue,
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
        Pageable pageable) {
            return ticketService.list(status, priority, clientId, overdue, pageable);
    }
}
