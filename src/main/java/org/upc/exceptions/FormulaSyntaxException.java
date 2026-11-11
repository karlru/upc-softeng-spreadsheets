package org.upc.exceptions;

public final class FormulaSyntaxException extends CellValueException {
    private final int position;

    public FormulaSyntaxException(String message, int position) {
        super(message + " (at character " + (position + 1) + ")");
        this.position = position;
    }

    public FormulaSyntaxException(String message) {
        super(message);
        this.position = -1;
    }

    public int getPosition() {
        return position;
    }
}
