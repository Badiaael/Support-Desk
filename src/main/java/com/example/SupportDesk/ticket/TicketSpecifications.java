package com.example.SupportDesk.ticket;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public final class TicketSpecifications {

    private TicketSpecifications() {
    }

    public static Specification<Ticket> withFilters(
            Status status, Priority priority, Long clientId, Boolean overdue, Instant now) {

        return (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();
            if (status != null) {
                conditions.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                conditions.add(cb.equal(root.get("priority"), priority));
            }
            if (clientId != null) {
                conditions.add(cb.equal(root.get("client").get("id"), clientId));
            }
            if (Boolean.TRUE.equals(overdue)) {
                conditions.add(cb.isNotNull(root.get("dueAt")));
                conditions.add(cb.lessThan(root.<Instant>get("dueAt"), now));
                conditions.add(root.get("status").in(Status.RESOLVED, Status.CLOSED).not());
            }
            return cb.and(conditions.toArray(new Predicate[0]));
        };
    }
}


//Un Predicate représente une condition logique utilisée dans une requête SQL
// root  : représente l'entite Ticket et permet d'acceder à ses attributs
// query : represente la requete en cours de construction 
// cd     : CriteriaBuilder , permet de construire les conditions de recherche 