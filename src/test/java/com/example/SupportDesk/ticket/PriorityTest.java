package com.example.SupportDesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PriorityTest {

    private static final Instant CREATED = Instant.parse("2026-11-25T10:00:00Z");

    @ParameterizedTest
    @CsvSource({
            "P1, 2026-11-25T18:00:00Z",
            "P2, 2026-11-27T10:00:00Z",
            "P3, 2026-11-30T10:00:00Z"
    })
    void dueAt_adds_the_deadline_of_the_priority(Priority priority, Instant expected) {
        assertThat(priority.dueAt(CREATED)).contains(expected);
    }

    @Test
    void p4_has_no_deadline() {
        assertThat(Priority.P4.dueAt(CREATED)).isEmpty();
    }

    @Test
    void deadlines_are_expressed_in_calendar_hours() {
        assertThat(Priority.P1.deadline()).contains(Duration.ofHours(8));
        assertThat(Priority.P2.deadline()).contains(Duration.ofHours(48));
        assertThat(Priority.P3.deadline()).contains(Duration.ofHours(120));
        assertThat(Priority.P4.deadline()).isEmpty();
    }

    @Test
    void deadline_ignores_weekends() {
        // Le 27/11/2026 est un vendredi : P2 (48 h) tombe un dimanche
        Instant friday = Instant.parse("2026-11-27T17:00:00Z");

        assertThat(Priority.P2.dueAt(friday))
                .contains(Instant.parse("2026-11-29T17:00:00Z"));
    }

    @Test
    void only_p1_and_p2_require_an_impact() {
        assertThat(Priority.P1.requiresImpact()).isTrue();
        assertThat(Priority.P2.requiresImpact()).isTrue();
        assertThat(Priority.P3.requiresImpact()).isFalse();
        assertThat(Priority.P4.requiresImpact()).isFalse();
    }
}