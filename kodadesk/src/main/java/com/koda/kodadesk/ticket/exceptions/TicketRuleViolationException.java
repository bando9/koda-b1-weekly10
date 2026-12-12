package com.koda.kodadesk.ticket.exceptions;

public class TicketRuleViolationException extends RuntimeException {
    public TicketRuleViolationException(String message) {
        super(message);
    }
}
