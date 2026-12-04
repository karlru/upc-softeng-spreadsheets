package org.upc.formula;

import org.upc.exceptions.FormulaSyntaxException;
import org.upc.formula.argument.Argument;
import org.upc.formula.argument.RangeArgument;
import org.upc.formula.argument.ValueArgument;
import org.upc.formula.expression.*;
import org.upc.formula.function.Average;
import org.upc.formula.function.Function;
import org.upc.formula.function.Max;
import org.upc.formula.function.Min;
import org.upc.formula.function.Sum;
import org.upc.formula.operator.Addition;
import org.upc.formula.operator.Division;
import org.upc.formula.operator.Multiplication;
import org.upc.formula.operator.Operator;
import org.upc.formula.operator.Subtraction;
import org.upc.model.CellCoordinate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FormulaParser {
    private static final Map<TokenType, Operator> OPERATORS = Map.of(
            TokenType.PLUS, new Addition(),
            TokenType.MINUS, new Subtraction(),
            TokenType.TIMES, new Multiplication(),
            TokenType.DIVIDE, new Division()
    );

    private static final Map<String, Function> FUNCTIONS = Map.of(
            "SUMA", new Sum(),
            "MIN", new Min(),
            "MAX", new Max(),
            "PROMEDIO", new Average()
    );

    private List<Token> tokens;
    private int index;

    public FormulaExpr parse(String formulaText) {
        tokens = new Lexer(formulaText).tokenize();
        index = 0;

        expect(TokenType.EQUALS, "A formula must start with '='");
        FormulaExpr expression = expression();
        if (!check(TokenType.EOF)) {
            throw new FormulaSyntaxException("Unexpected '" + peek().text() + "'", peek().position());
        }
        return expression;
    }

    private FormulaExpr expression() {
        FormulaExpr left = term();
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            left = new BinaryOperation(operator(advance()), left, term());
        }
        if (check(TokenType.COLON)) {
            if (peek(1).type() == TokenType.IDENT) {
                throw new FormulaSyntaxException("A range can only be used as an argument of a function", peek().position());
            }
            throw new FormulaSyntaxException("Expected a cell reference after ':'", peek().position());
        }
        return left;
    }

    private FormulaExpr term() {
        FormulaExpr left = unary();
        while (check(TokenType.TIMES) || check(TokenType.DIVIDE)) {
            left = new BinaryOperation(operator(advance()), left, unary());
        }
        return left;
    }

    private FormulaExpr unary() {
        if (check(TokenType.MINUS)) {
            advance();
            return new Negation(unary());
        }
        return primary();
    }

    private FormulaExpr primary() {
        Token token = peek();
        switch (token.type()) {
            case NUMBER:
                advance();
                return new NumberLiteral(Double.parseDouble(token.text()));

            case IDENT:
                advance();
                if (check(TokenType.LPAREN)) {
                    return functionCall(token);
                }
                return new CellReference(cellCoordinate(token));

            case LPAREN:
                Token open = advance();
                FormulaExpr inner = expression();
                if (!check(TokenType.RPAREN)) {
                    throw new FormulaSyntaxException("Missing ')' to close this '('", open.position());
                }
                advance();
                return inner;

            default:
                throw expectedValue(token);
        }
    }

    private FormulaExpr functionCall(Token nameToken) {
        String name = nameToken.text().toUpperCase(Locale.ROOT);
        Function function = FUNCTIONS.get(name);
        if (function == null) {
            throw new FormulaSyntaxException("Unknown function '" + nameToken.text() + "'", nameToken.position());
        }

        Token open = advance();     // '('
        List<Argument> arguments = new ArrayList<>();
        if (!check(TokenType.RPAREN)) {
            arguments.add(argument());
            while (check(TokenType.SEMICOLON)) {
                advance();
                arguments.add(argument());
            }
        }
        if (!check(TokenType.RPAREN)) {
            throw new FormulaSyntaxException("Missing ')' to close the arguments of " + name, open.position());
        }
        advance();

        if (arguments.isEmpty()) {
            throw new FormulaSyntaxException(name + " needs at least one argument", nameToken.position());
        }
        return new FunctionCall(function, arguments);
    }

    private Operator operator(Token token) {
        Operator operator = OPERATORS.get(token.type());
        if (operator == null) {
            throw new FormulaSyntaxException("Expected an operator", token.position());
        }
        return operator;
    }

    private Argument argument() {
        if (check(TokenType.IDENT) && peek(1).type() == TokenType.COLON) {
            Token start = advance();
            advance();              // ':'
            Token end = expect(TokenType.IDENT, "Expected a cell reference after ':'");
            return new RangeArgument(range(cellCoordinate(start), cellCoordinate(end), start));
        }
        return new ValueArgument(expression());
    }

    private CellRange range(CellCoordinate first, CellCoordinate second, Token start) {
        int fromColumn = Math.min(first.columnIndex(), second.columnIndex());
        int toColumn = Math.max(first.columnIndex(), second.columnIndex());
        int fromRow = Math.min(first.row(), second.row());
        int toRow = Math.max(first.row(), second.row());

        return new CellRange(coordinate(fromColumn, fromRow), coordinate(toColumn, toRow));
    }

    private CellCoordinate cellCoordinate(Token token) {
        String text = token.text();
        int endOfColumn = 0;
        while (endOfColumn < text.length() && isLetter(text.charAt(endOfColumn))) {
            endOfColumn++;
        }
        try {
            String column = text.substring(0, endOfColumn).toUpperCase(Locale.ROOT);
            return new CellCoordinate(column, Integer.parseInt(text.substring(endOfColumn)));
        } catch (IllegalArgumentException e) {
            throw new FormulaSyntaxException("Invalid cell reference '" + text + "'", token.position());
        }
    }

    private static CellCoordinate coordinate(int columnIndex, int row) {
        return new CellCoordinate(CellCoordinate.columnLabel(columnIndex), row);
    }

    private Token expect(TokenType type, String message) {
        if (!check(type)) {
            throw new FormulaSyntaxException(message, peek().position());
        }
        return advance();
    }

    private FormulaSyntaxException expectedValue(Token token) {
        String found = token.type() == TokenType.EOF ? "end of formula" : "'" + token.text() + "'";
        return new FormulaSyntaxException("Expected a value, found " + found, token.position());
    }

    private boolean check(TokenType type) {
        return peek().type() == type;
    }

    private Token peek() {
        return peek(0);
    }

    private Token peek(int offset) {
        return tokens.get(Math.min(index + offset, tokens.size() - 1));
    }

    private Token advance() {
        return tokens.get(index++);
    }

    private static boolean isLetter(char character) {
        return (character >= 'a' && character <= 'z') || (character >= 'A' && character <= 'Z');
    }
}
