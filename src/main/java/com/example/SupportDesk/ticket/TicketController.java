package com.example.SupportDesk.ticket;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

import com.example.SupportDesk.ticket.comment.dto.CommentRequest;
import com.example.SupportDesk.ticket.comment.dto.CommentResponse;
import com.example.SupportDesk.ticket.dto.PageResponse;
import com.example.SupportDesk.ticket.dto.TicketSummaryResponse;
import com.example.SupportDesk.ticket.dto.StatusChangeRequest;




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

    @GetMapping("/{id}")
    public TicketDetailResponse get(@PathVariable Long id) {
        return ticketService.getById(id);
    }
    
    @PatchMapping("/{id}/status")
    public TicketDetailResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeRequest request) {
        return ticketService.changeStatus(id, request.status());
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@PathVariable Long id,@Valid @RequestBody CommentRequest request) {
        return ticketService.addComment(id, request);
    }
}
