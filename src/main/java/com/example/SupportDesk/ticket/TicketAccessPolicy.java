package com.example.SupportDesk.ticket;

import java.util.EnumSet;
import java.util.Set;

import com.example.SupportDesk.auth.Actor;

public final class TicketAccessPolicy {

    private TicketAccessPolicy() {
    }

    public static boolean canView(Actor actor, Ticket ticket) {
        return actor.isStaff() || ticket.getClient().getId().equals(actor.clientId());
    }

    public static Set<Status> allowedTargets(Actor actor, Ticket ticket) {
        Set<Status> workflow = ticket.getStatus().allowedTargets();

        if (actor.isStaff()) {
            return workflow;
        }
        if (actor.isClient()
                && ticket.getStatus() == Status.RESOLVED
                && workflow.contains(Status.IN_PROGRESS)) {
            return EnumSet.of(Status.IN_PROGRESS);
        }
        return EnumSet.noneOf(Status.class);
    }

    public static boolean canChangeStatus(Actor actor, Ticket ticket, Status target) {
        return allowedTargets(actor, ticket).contains(target);
    }
}