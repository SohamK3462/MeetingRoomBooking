package com.org.booking.exception;

public class ConferenceRoomBookingException extends Exception {
    public ConferenceRoomBookingException(String message) {
        super(message);
    }

    public ConferenceRoomBookingException(String message, Throwable cause) {
        super(message, cause);
    }
}
