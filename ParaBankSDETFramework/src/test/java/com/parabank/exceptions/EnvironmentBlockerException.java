
package com.parabank.exceptions;

public class EnvironmentBlockerException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EnvironmentBlockerException(String message) {

        super(message);
    }
}
