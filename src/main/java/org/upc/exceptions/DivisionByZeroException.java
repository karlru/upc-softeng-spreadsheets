package org.upc.exceptions;

public final class DivisionByZeroException extends CellValueException {
    public DivisionByZeroException(String message) {
        super(message);
    }
}
