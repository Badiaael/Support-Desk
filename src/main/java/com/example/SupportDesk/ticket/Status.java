package com.example.SupportDesk.ticket;


import java.util.EnumSet;
import java.util.Set;

public enum Status {
    NEW,
    IN_PROGRESS,
    WAITING_CLIENT,
    RESOLVED,
    CLOSED;

    public Set<Status> allowedTargets() {
        return switch (this) {
            case NEW -> EnumSet.of(IN_PROGRESS);
            case IN_PROGRESS -> EnumSet.of(WAITING_CLIENT, RESOLVED);
            case WAITING_CLIENT -> EnumSet.of(IN_PROGRESS);
            case RESOLVED -> EnumSet.of(IN_PROGRESS, CLOSED);
            case CLOSED -> EnumSet.noneOf(Status.class);
        };
    }

    public boolean canTransitionTo (Status target){
        return allowedTargets().contains(target);
    }
}
