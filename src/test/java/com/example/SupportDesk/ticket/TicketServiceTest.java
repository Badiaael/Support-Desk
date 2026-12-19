package com.example.SupportDesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.SupportDesk.auth.Actor;
import com.example.SupportDesk.auth.Role;
import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.client.ClientRepository;
import com.example.SupportDesk.shared.error.BusinessValidationException;
import com.example.SupportDesk.shared.error.ForbiddenException;
import com.example.SupportDesk.shared.error.NotFoundException;
import com.example.SupportDesk.ticket.comment.CommentRepository;
import com.example.SupportDesk.ticket.dto.TicketCreateRequest;
import com.example.SupportDesk.ticket.dto.TicketDetailResponse;

class TicketServiceTest {

    private static final Actor TECH = new Actor("tech", Role.TECHNICIAN, null);
    private static final Actor CLIENT_1 = new Actor("client1", Role.CLIENT, 1L);

    private TicketRepository ticketRepository;
    private ClientRepository clientRepository;
    private TicketService service;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        clientRepository = mock(ClientRepository.class);
        CommentRepository commentRepository = mock(CommentRepository.class);
        service = new TicketService(ticketRepository, clientRepository, commentRepository);
    }

    private TicketCreateRequest request(Long clientId, Priority priority, String impact) {
        return new TicketCreateRequest(clientId, "CRM", "Erreur à l'ouverture",
                "Détails", null, impact, priority);
    }

    private Ticket ticketOf(long clientId) {
        Client client = mock(Client.class);
        when(client.getId()).thenReturn(clientId);
        return new Ticket(client, "CRM", "Erreur à l'ouverture", "Détails",
                null, null, Priority.P3, Instant.parse("2026-12-01T10:00:00Z"));
    }

    private Ticket resolvedTicketOf(long clientId) {
        Ticket t = ticketOf(clientId);
        t.changeStatus(Status.IN_PROGRESS, Instant.now());
        t.changeStatus(Status.RESOLVED, Instant.now());
        return t;
    }

    @Test
    void p1_without_impact_is_refused() {
        assertThatThrownBy(() -> service.create(request(1L, Priority.P1, null), TECH))
                .isInstanceOf(BusinessValidationException.class);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void p2_with_blank_impact_is_refused() {
        assertThatThrownBy(() -> service.create(request(1L, Priority.P2, "   "), TECH))
                .isInstanceOf(BusinessValidationException.class);
    }

    @Test
    void unknown_client_gives_not_found() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(99L, Priority.P3, null), TECH))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void p3_without_impact_is_created_with_deadline() {
        Client client = new Client("Acme", "contact@acme.ma");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketDetailResponse response = service.create(request(1L, Priority.P3, null), TECH);

        assertThat(response.status()).isEqualTo(Status.NEW);
        assertThat(response.dueAt()).isNotNull();
        assertThat(response.impact()).isNull();
    }

    @Test
    void p4_has_no_deadline() {
        Client client = new Client("Acme", "contact@acme.ma");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketDetailResponse response = service.create(request(1L, Priority.P4, null), TECH);

        assertThat(response.dueAt()).isNull();
    }

    @Test
    void client_cannot_read_ticket_of_another_client() {
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(ticketOf(2L)));

        assertThatThrownBy(() -> service.getById(5L, CLIENT_1))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void client_can_reopen_own_resolved_ticket() {
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(resolvedTicketOf(1L)));

        TicketDetailResponse response = service.changeStatus(5L, Status.IN_PROGRESS, CLIENT_1);

        assertThat(response.status()).isEqualTo(Status.IN_PROGRESS);
        assertThat(response.resolvedAt()).isNull();
    }

    @Test
    void client_cannot_close_a_ticket() {
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(resolvedTicketOf(1L)));

        assertThatThrownBy(() -> service.changeStatus(5L, Status.CLOSED, CLIENT_1))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void technician_gets_an_error_for_an_invalid_transition() {
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(ticketOf(1L)));

        assertThatThrownBy(() -> service.changeStatus(5L, Status.CLOSED, TECH))
                .isInstanceOf(InvalidTransitionException.class);
    }
}