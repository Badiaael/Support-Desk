package com.example.SupportDesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.example.SupportDesk.client.Client;

class TicketStatusTest {
    private static final Instant CREATED = Instant.parse("2026-11-25T10:00:00Z");
    private static final Instant LATER = Instant.parse ("2026-11-25T12:00:00Z");

    private Ticket newTicket(){
        Client client = new Client("Acme","Acme@gmail.com");
        return new Ticket(client , "CRM" , "Error in the opening ", "detalis ", null , "blocking" , Priority.P1 , CREATED);
    }

    @Test 
    void new_ticket_has_status_new_and_deadline() {
        Ticket t = newTicket();
        assertThat(t.getStatus()).isEqualTo(Status.NEW);
        assertThat(t.getDueAt()).isEqualTo(Instant.parse("2026-11-25T18:00:00Z"));
    }

    @Test
    void resolving_records_resolved_at() {
        Ticket t = newTicket();
        t.changeStatus(Status.IN_PROGRESS, LATER);
        t.changeStatus(Status.RESOLVED, LATER);
        assertThat(t.getResolvedAt()).isEqualTo(LATER);
    }

    @Test
    void reopening_clears_resolved_at() {
        Ticket t = newTicket();
        t.changeStatus(Status.IN_PROGRESS, LATER);
        t.changeStatus(Status.RESOLVED, LATER);
        t.changeStatus(Status.IN_PROGRESS, LATER);
        assertThat(t.getResolvedAt()).isNull();
    }

    @Test
    void forbidden_transition_throws_and_changes_nothing() {
        Ticket t = newTicket();
        assertThatThrownBy(() -> t.changeStatus(Status.CLOSED, LATER))
                .isInstanceOf(InvalidTransitionException.class);
        assertThat(t.getStatus()).isEqualTo(Status.NEW);
    }

    @Test
    void overdue_only_when_open_and_past_due() {
        Ticket t = newTicket();
        Instant afterDue = Instant.parse("2026-11-26T00:00:00Z");
        assertThat(t.isOverdue(LATER)).isFalse();
        assertThat(t.isOverdue(afterDue)).isTrue();
        t.changeStatus(Status.IN_PROGRESS, LATER);
        t.changeStatus(Status.RESOLVED, LATER);
        assertThat(t.isOverdue(afterDue)).isFalse();
    }
}
