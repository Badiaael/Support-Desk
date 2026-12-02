package com.example.SupportDesk.ticket;

public class InvalidTransitionException extends RuntimeException{
    public InvalidTransitionException(Status from , Status to){
        super("Invalid transition : " + from + " to " + to) ;
    }
}
