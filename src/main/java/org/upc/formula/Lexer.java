package org.upc.formula;

import org.upc.exceptions.FormulaSyntaxException;

import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private final String text;
    private int position;

    public Lexer(String text) {
        this.text = text;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (position < text.length()) {
            char character = text.charAt(position);
            if (Character.isWhitespace(character)) {
                position++;
            } else if (isDigit(character)) {
                tokens.add(number());
            } else if (isLetter(character)) {
                tokens.add(identifier());
            } else {
                tokens.add(symbol());
            }
        }

        tokens.add(new Token(TokenType.EOF, "", text.length()));
        return tokens;
    }

    private Token number() {
        int start = position;
        while (position < text.length() && isDigit(text.charAt(position))) {
            position++;
        }
        // The decimal part is only part of the number if at least one digit follows the dot.
        if (position + 1 < text.length() && text.charAt(position) == '.' && isDigit(text.charAt(position + 1))) {
            position++;
            while (position < text.length() && isDigit(text.charAt(position))) {
                position++;
            }
        }
        return new Token(TokenType.NUMBER, text.substring(start, position), start);
    }

    private Token identifier() {
        int start = position;
        while (position < text.length() && isLetterOrDigit(text.charAt(position))) {
            position++;
        }
        return new Token(TokenType.IDENT, text.substring(start, position), start);
    }

    private Token symbol() {
        int start = position;
        char character = text.charAt(position++);
        TokenType type = switch (character) {
            case '+' -> TokenType.PLUS;
            case '-' -> TokenType.MINUS;
            case '*' -> TokenType.TIMES;
            case '/' -> TokenType.DIVIDE;
            case '(' -> TokenType.LPAREN;
            case ')' -> TokenType.RPAREN;
            case ';', ',' -> TokenType.SEMICOLON;
            case ':' -> TokenType.COLON;
            case '=' -> TokenType.EQUALS;
            default -> throw new FormulaSyntaxException("Unexpected character '" + character + "'", start);
        };
        return new Token(type, String.valueOf(character), start);
    }

    private static boolean isDigit(char character) {
        return character >= '0' && character <= '9';
    }

    private static boolean isLetter(char character) {
        return (character >= 'a' && character <= 'z') || (character >= 'A' && character <= 'Z');
    }

    private static boolean isLetterOrDigit(char character) {
        return isLetter(character) || isDigit(character);
    }
}
