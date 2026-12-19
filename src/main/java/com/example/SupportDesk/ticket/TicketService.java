package com.example.SupportDesk.ticket;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.SupportDesk.auth.Actor;
import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.client.ClientRepository;
import com.example.SupportDesk.shared.error.BusinessValidationException;
import com.example.SupportDesk.shared.error.ForbiddenException;
import com.example.SupportDesk.shared.error.NotFoundException;
import com.example.SupportDesk.ticket.comment.Comment;
import com.example.SupportDesk.ticket.comment.CommentRepository;
import com.example.SupportDesk.ticket.comment.dto.CommentRequest;
import com.example.SupportDesk.ticket.comment.dto.CommentResponse;
import com.example.SupportDesk.ticket.dto.PageResponse;
import com.example.SupportDesk.ticket.dto.TicketCreateRequest;
import com.example.SupportDesk.ticket.dto.TicketDetailResponse;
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
    public TicketDetailResponse create(TicketCreateRequest request, Actor actor) {
        checkImpactRule(request);

        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new NotFoundException("Client introuvable : " + request.clientId()));

        Ticket ticket = new Ticket(
                client,
                request.application().trim(),
                request.title().trim(),
                request.description().trim(),
                blankToNull(request.stepsToReproduce()),
                blankToNull(request.impact()),
                request.priority(),
                Instant.now());

        return detail(ticketRepository.save(ticket), List.of(), actor);
    }

    @Transactional(readOnly = true)
    public PageResponse<TicketSummaryResponse> list(
            Status status, Priority priority, Long clientId, Boolean overdue,
            Pageable pageable, Actor actor) {

        Long effectiveClientId = actor.isClient() ? actor.clientId() : clientId;
        Instant now = Instant.now();
        var spec = TicketSpecifications.withFilters(status, priority, effectiveClientId, overdue, now);

        return PageResponse.from(
                ticketRepository.findAll(spec, pageable),
                ticket -> TicketSummaryResponse.from(ticket, now));
    }

    @Transactional(readOnly = true)
    public TicketDetailResponse getById(Long id, Actor actor) {
        Ticket ticket = findVisible(id, actor);
        return detail(ticket, commentRepository.findByTicketIdOrderByCreatedAtAscIdAsc(id), actor);
    }

    @Transactional
    public TicketDetailResponse changeStatus(Long id, Status target, Actor actor) {
        Ticket ticket = findVisible(id, actor);

        if (actor.isClient() && !TicketAccessPolicy.canChangeStatus(actor, ticket, target)) {
            throw new ForbiddenException("Vous pouvez seulement rouvrir un ticket résolu");
        }

        ticket.changeStatus(target, Instant.now());
        return detail(ticket, commentRepository.findByTicketIdOrderByCreatedAtAscIdAsc(id), actor);
    }

    @Transactional
    public CommentResponse addComment(Long ticketId, CommentRequest request, Actor actor) {
        Ticket ticket = findVisible(ticketId, actor);
        Comment comment = new Comment(ticket, actor.username(), request.body().trim(), Instant.now());
        return CommentResponse.from(commentRepository.save(comment));
    }

    private Ticket findVisible(Long id, Actor actor) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ticket introuvable : " + id));

        if (!TicketAccessPolicy.canView(actor, ticket)) {
            throw new NotFoundException("Ticket introuvable : " + id);
        }
        return ticket;
    }

    private TicketDetailResponse detail(Ticket ticket, List<Comment> comments, Actor actor) {
        return TicketDetailResponse.from(ticket, comments, TicketAccessPolicy.allowedTargets(actor, ticket));
    }

    private void checkImpactRule(TicketCreateRequest request) {
        boolean impactMissing = request.impact() == null || request.impact().isBlank();

        if (request.priority().requiresImpact() && impactMissing) {
            throw new BusinessValidationException(
                    "impact", "L'impact est obligatoire pour les priorités P1 et P2");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}