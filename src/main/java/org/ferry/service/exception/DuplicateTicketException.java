package org.ferry.service.exception;

public class DuplicateTicketException extends Exception {
    public DuplicateTicketException(String message) {
        super(message);
    }
}
