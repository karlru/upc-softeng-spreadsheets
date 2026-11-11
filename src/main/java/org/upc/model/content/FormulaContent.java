package org.upc.model.content;

import org.upc.formula.FormulaExpr;
import org.upc.model.CellValueResolver;

public final class FormulaContent extends CellContent {
    private final FormulaExpr expression;

    public FormulaContent(String formulaText, FormulaExpr expression) {
        super(formulaText);
        this.expression = expression;
    }

    public FormulaExpr getExpression() {
        return expression;
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        // TODO: evaluate the parsed expression, reading the referenced cells through the
        //  resolver; problems must be reported with the typed CellValueException subclasses
        return 0;
    }

    @Override
    public String getValueAsString(CellValueResolver resolver) {
        // TODO: return the textual representation of the computed value, not the formula itself
        return getContentText();
    }
}
