package org.upc.exceptions;

public class SpreadsheetFileException extends RuntimeException {
    public SpreadsheetFileException(String message) {
        super(message);
    }

    public SpreadsheetFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
