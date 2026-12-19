package com.example.SupportDesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.example.SupportDesk.auth.Actor;
import com.example.SupportDesk.auth.Role;
import com.example.SupportDesk.client.Client;

class TicketAccessPolicyTest {

    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");
    private static final Actor TECH = new Actor("tech", Role.TECHNICIAN, null);
    private static final Actor ADMIN = new Actor("admin", Role.ADMIN, null);
    private static final Actor CLIENT_1 = new Actor("client1", Role.CLIENT, 1L);

    private Ticket ticketOf(long clientId) {
        Client client = mock(Client.class);
        when(client.getId()).thenReturn(clientId);
        return new Ticket(client, "CRM", "Erreur à l'ouverture", "Détails",
                null, null, Priority.P3, NOW);
    }

    private Ticket resolvedTicketOf(long clientId) {
        Ticket t = ticketOf(clientId);
        t.changeStatus(Status.IN_PROGRESS, NOW);
        t.changeStatus(Status.RESOLVED, NOW);
        return t;
    }

    @Test
    void staff_sees_every_ticket() {
        Ticket other = ticketOf(2L);
        assertThat(TicketAccessPolicy.canView(TECH, other)).isTrue();
        assertThat(TicketAccessPolicy.canView(ADMIN, other)).isTrue();
    }

    @Test
    void client_sees_only_own_tickets() {
        assertThat(TicketAccessPolicy.canView(CLIENT_1, ticketOf(1L))).isTrue();
        assertThat(TicketAccessPolicy.canView(CLIENT_1, ticketOf(2L))).isFalse();
    }

    @Test
    void staff_gets_the_whole_workflow() {
        Ticket t = ticketOf(1L);
        assertThat(TicketAccessPolicy.allowedTargets(TECH, t)).containsExactly(Status.IN_PROGRESS);
    }

    @Test
    void client_can_only_reopen_a_resolved_ticket() {
        Ticket resolved = resolvedTicketOf(1L);
        assertThat(TicketAccessPolicy.allowedTargets(CLIENT_1, resolved))
                .containsExactly(Status.IN_PROGRESS);
        assertThat(TicketAccessPolicy.canChangeStatus(CLIENT_1, resolved, Status.CLOSED)).isFalse();
    }

    @Test
    void client_cannot_change_status_of_open_ticket() {
        Ticket t = ticketOf(1L);
        assertThat(TicketAccessPolicy.allowedTargets(CLIENT_1, t)).isEmpty();
    }
}