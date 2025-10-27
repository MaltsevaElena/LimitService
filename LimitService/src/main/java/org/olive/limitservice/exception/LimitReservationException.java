package org.olive.limitservice.exception;

/**
 * LimitExceededException.
 *
 * @author Elena Maltseva
 */
public class LimitReservationException extends RuntimeException {

    String message;

    public LimitReservationException(String message) {
        this.message = message;
    }
}
