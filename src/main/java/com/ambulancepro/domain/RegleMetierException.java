package com.ambulancepro.domain;

/** Raised when an action breaks a rule of the cahier des charges (wrong state, missing permit…). */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
