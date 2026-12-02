package com.example.SupportDesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StatusTest {
    @ParameterizedTest
    @CsvSource({
            "NEW, IN_PROGRESS",
            "IN_PROGRESS, WAITING_CLIENT",
            "WAITING_CLIENT, IN_PROGRESS",
            "IN_PROGRESS, RESOLVED",
            "RESOLVED, IN_PROGRESS",
            "RESOLVED, CLOSED"
    })
    void allowed_transitions(Status from, Status to) {
        assertThat(from.canTransitionTo(to)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "NEW, RESOLVED",
            "NEW, CLOSED",
            "WAITING_CLIENT, RESOLVED",
            "CLOSED, IN_PROGRESS",
            "CLOSED, NEW",
            "RESOLVED, NEW"
    })
    void forbidden_transitions(Status from, Status to) {
        assertThat(from.canTransitionTo(to)).isFalse();
    }
}
