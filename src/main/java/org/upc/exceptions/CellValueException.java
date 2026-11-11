package org.upc.exceptions;

public abstract class CellValueException extends RuntimeException {
    protected CellValueException(String message) {
        super(message);
    }
}
