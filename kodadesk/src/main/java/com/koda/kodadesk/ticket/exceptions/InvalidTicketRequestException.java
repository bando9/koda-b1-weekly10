package com.koda.kodadesk.ticket.exceptions;

public class InvalidTicketRequestException extends RuntimeException {
    public InvalidTicketRequestException(String message) {
        super(message);
    }
}
