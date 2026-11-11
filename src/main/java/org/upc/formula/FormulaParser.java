package org.upc.formula;

import org.upc.exceptions.FormulaSyntaxException;

import java.util.ArrayDeque;
import java.util.Deque;

// TODO: turn this into a lexer plus a recursive-descent parser that returns the root of a real AST (FormulaExpr).
// TODO; validate() is temporary, only rejects formulas that are obviously wrong, it should be deleted and every syntax error reported from the parser itself

public class FormulaParser {
    public FormulaExpr parse(String formulaText) {
        validate(formulaText);
        // TODO: replace this placeholder with the root of the AST built by the real parser
        return new UnparsedFormula(formulaText);
    }

    private void validate(String formulaText) {
        if (!formulaText.startsWith("=")) {
            throw new FormulaSyntaxException("A formula must start with '='");
        }

        String body = formulaText.substring(1).trim();
        if (body.isEmpty()) {
            throw new FormulaSyntaxException("Empty formula");
        }

        Deque<Integer> openParentheses = new ArrayDeque<>();
        for (int position = 1; position < formulaText.length(); position++) {
            char character = formulaText.charAt(position);
            if (Character.isWhitespace(character)) {
                continue;
            }
            if (character == '(') {
                openParentheses.push(position);
            } else if (character == ')') {
                if (openParentheses.isEmpty()) {
                    throw new FormulaSyntaxException("Unexpected ')'", position);
                }
                openParentheses.pop();
            }
        }
        if (!openParentheses.isEmpty()) {
            throw new FormulaSyntaxException("Missing ')' to close this '('", openParentheses.peek());
        }

        char last = body.charAt(body.length() - 1);
        if ("+-*/^;:".indexOf(last) >= 0) {
            throw new FormulaSyntaxException("Formula ends unexpectedly", formulaText.lastIndexOf(last));
        }
    }
}
