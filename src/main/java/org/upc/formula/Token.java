package org.upc.formula;

public record Token(TokenType type, String text, int position) {
}
