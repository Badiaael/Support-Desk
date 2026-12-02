package com.example.SupportDesk.ticket.comment;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.ticket.Priority;
import com.example.SupportDesk.ticket.Ticket;

class CommentTest {
    private static final Instant NOW = Instant.parse("2026-11-25T10:00:00Z");

    @Test 
    void comment_keeps_its_values() {
        Ticket ticket = new Ticket(new Client("Acme", "a@acme.ma"), "CRM",
                "Erreur à l'ouverture", "Détails", null, null, Priority.P3, NOW);

        Comment c = new Comment(ticket, "Sara", "Je regarde", NOW);

        assertThat(c.getAuthor()).isEqualTo("Sara");
        assertThat(c.getBody()).isEqualTo("Je regarde");
        assertThat(c.getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    void comment_has_no_setter() {
        boolean hasSetter = Arrays.stream(Comment.class.getDeclaredMethods())
                .map(Method::getName)
                .anyMatch(name -> name.startsWith("set"));

        assertThat(hasSetter).isFalse();
    }
}
