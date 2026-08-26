package com.dstack.deliverycalc.application;

/**
 * A quote request referenced something that doesn't exist or isn't offered
 * (unknown/inactive city, unknown option code). Maps to a 422 in the web
 * layer.
 */
public class InvalidQuoteRequestException extends RuntimeException {

    private final String field;

    public InvalidQuoteRequestException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String field() {
        return field;
    }
}
