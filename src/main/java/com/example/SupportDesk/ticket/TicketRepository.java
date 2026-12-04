package com.example.SupportDesk.ticket;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;
import java.time.Instant;
import java.util.List;

public interface TicketRepository
        extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {
    @Override
    @EntityGraph(attributePaths = "client")
    Page<Ticket> findAll(Specification<Ticket> spec, Pageable pageable);

    List <Ticket> findByClientIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(Long clientId, Instant from , Instant to);
    //Récupérer tous les tickets appartenant au client demandé, dont la date de création est comprise entre le début du mois et le début du mois suivant.
}