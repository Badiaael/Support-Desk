package com.example.SupportDesk.ticket;

import java.time.Instant;
import java.util.List;
import com.example.SupportDesk.ticket.comment.CommentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.client.ClientRepository;
import com.example.SupportDesk.shared.error.BusinessValidationException;
import com.example.SupportDesk.shared.error.NotFoundException;
import com.example.SupportDesk.ticket.dto.TicketCreateRequest;
import com.example.SupportDesk.ticket.dto.TicketDetailResponse;
import org.springframework.data.domain.Pageable;

import com.example.SupportDesk.ticket.comment.Comment;
import com.example.SupportDesk.ticket.comment.dto.CommentRequest;
import com.example.SupportDesk.ticket.comment.dto.CommentResponse;
import com.example.SupportDesk.ticket.dto.PageResponse;
import com.example.SupportDesk.ticket.dto.TicketSummaryResponse;


@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ClientRepository clientRepository;
    private final CommentRepository commentRepository;

    public TicketService(TicketRepository ticketRepository, ClientRepository clientRepository, CommentRepository commentRepository) {
        this.ticketRepository = ticketRepository;
        this.clientRepository = clientRepository;
        this.commentRepository = commentRepository;
    }

    @Transactional
    public TicketDetailResponse create(TicketCreateRequest request) {
        checkImpactRule(request);

        Client client = clientRepository.findById(request.clientId()).orElseThrow(() -> new NotFoundException("Client not found : " + request.clientId()));

        Ticket ticket = new Ticket(
                client,
                request.application().trim(),
                request.title().trim(),
                request.description().trim(),
                blankToNull(request.stepsToReproduce()),
                blankToNull(request.impact()),
                request.priority(),
                Instant.now());

        return TicketDetailResponse.from(ticketRepository.save(ticket), List.of());
    }

    private void checkImpactRule(TicketCreateRequest request) {
        boolean impactMissing = request.impact() == null || request.impact().isBlank();

        if (request.priority().requiresImpact() && impactMissing) {
            throw new BusinessValidationException(
                    "impact",
                    "The impact is required in P1 and P2 priorities");
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<TicketSummaryResponse> list(
        Status status, Priority priority, Long clientId, Boolean overdue, Pageable pageable) {

        Instant now = Instant.now();
        var spec = TicketSpecifications.withFilters(status, priority, clientId, overdue, now);

        return PageResponse.from(
            ticketRepository.findAll(spec, pageable),
            ticket -> TicketSummaryResponse.from(ticket, now));
    }


    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    } //Cette méthode permet de nettoyer les chaines de caractères facultatives
    //Elle utilise un opérateur appelé opérateur ternaire
    //Sa structure générale est : condition ? valeur_si_vrai : valeur_si_faux;

    @Transactional
    public TicketDetailResponse changeStatus(Long id ,Status target){
        Ticket ticket = ticketRepository.findById(id).orElseThrow(() -> new NotFoundException("Ticket not found : " + id));
        ticket.changeStatus(target, Instant.now());
        return TicketDetailResponse.from(ticket,commentRepository.findByTicketIdOrderByCreatedAtAscIdAsc(ticket.getId()));
    }

    @Transactional(readOnly = true)
    public TicketDetailResponse getById(Long id) {Ticket ticket = ticketRepository.findById(id).orElseThrow(() -> new NotFoundException("Ticket introuvable : " + id));
        return TicketDetailResponse.from(ticket,commentRepository.findByTicketIdOrderByCreatedAtAscIdAsc(id));
    }

    @Transactional
    public CommentResponse addComment(Long ticketId, CommentRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new NotFoundException("Ticket introuvable : " + ticketId));
        Comment comment = new Comment(ticket,request.author().trim(),request.body().trim(),Instant.now());
        return CommentResponse.from(commentRepository.save(comment));
}
}
