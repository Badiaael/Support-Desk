package com.example.SupportDesk.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.client.ClientRepository;
import com.example.SupportDesk.shared.error.BusinessValidationException;
import com.example.SupportDesk.shared.error.NotFoundException;
import com.example.SupportDesk.ticket.comment.CommentRepository;
import com.example.SupportDesk.ticket.dto.TicketCreateRequest;
import com.example.SupportDesk.ticket.dto.TicketDetailResponse;

class TicketServiceTest {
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

    @Test 
    void p1_without_impact_is_refused() {
        assertThatThrownBy(() -> service.create(request(1L, Priority.P1, null)))
                .isInstanceOf(BusinessValidationException.class);
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void p2_with_blank_impact_is_refused() {
        assertThatThrownBy(() -> service.create(request(1L, Priority.P2, "   ")))
                .isInstanceOf(BusinessValidationException.class);
    }

    @Test
    void unknown_client_gives_not_found() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(99L, Priority.P3, null)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void p3_without_impact_is_created_with_deadline() {
        Client client = new Client("Acme", "contact@acme.ma");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketDetailResponse response = service.create(request(1L, Priority.P3, null));

        assertThat(response.status()).isEqualTo(Status.NEW);
        assertThat(response.dueAt()).isNotNull();
        assertThat(response.impact()).isNull();
    }

    @Test
    void p4_has_no_deadline() {
        Client client = new Client("Acme", "contact@acme.ma");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(i -> i.getArgument(0));

        TicketDetailResponse response = service.create(request(1L, Priority.P4, null));

        assertThat(response.dueAt()).isNull();
    }
    
}
