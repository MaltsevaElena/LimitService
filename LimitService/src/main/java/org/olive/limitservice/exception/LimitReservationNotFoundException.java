package org.olive.limitservice.exception;

/**
 * LimitReservationNotFoundException.
 *
 * @author Elena Maltseva
 */
public class LimitReservationNotFoundException extends RuntimeException {

    String message;

    public LimitReservationNotFoundException(String message) {
        this.message = message;
    }
}
