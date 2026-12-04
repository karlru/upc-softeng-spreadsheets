package org.upc.model.content;

import org.upc.formula.expression.FormulaExpr;
import org.upc.formula.FormulaParser;

public class CellContentFactory {
    private final FormulaParser formulaParser = new FormulaParser();

    public CellContent create(String contentText) {
        String trimmed = contentText.trim();
        if (trimmed.startsWith("=")) {
            FormulaExpr expression = formulaParser.parse(trimmed);
            return new FormulaContent(trimmed, expression);
        }
        if (NumericContent.isNumericText(trimmed)) {
            return new NumericContent(Double.parseDouble(trimmed));
        }
        return new TextContent(contentText);
    }
}
