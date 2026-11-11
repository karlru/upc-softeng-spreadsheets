package org.upc.exceptions;

public final class NonNumericOperandException extends CellValueException {
    public NonNumericOperandException(String message) {
        super(message);
    }
}
