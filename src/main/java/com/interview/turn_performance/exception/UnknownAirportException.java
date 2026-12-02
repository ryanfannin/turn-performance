package com.interview.turn_performance.exception;

public class UnknownAirportException extends RuntimeException {

    public UnknownAirportException(String airportCode) {
        super("Unknown airport code: " + airportCode);
    }
}
