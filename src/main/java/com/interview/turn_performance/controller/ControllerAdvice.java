package com.interview.turn_performance.controller;

import com.interview.turn_performance.exception.UnknownAirportException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ControllerAdvice {

    @ExceptionHandler(UnknownAirportException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUnknownAirportException(UnknownAirportException ex) {
        return ex.getMessage();
    }

}
