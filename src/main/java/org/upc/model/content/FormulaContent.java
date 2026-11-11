package org.upc.model.content;

import org.upc.model.CellValueResolver;

public final class FormulaContent extends CellContent {
    public FormulaContent(String formulaText) {
        super(formulaText);
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        // TODO: evaluate the formula, using the resolver to read referenced cells
        return 0;
    }

    @Override
    public String getValueAsString(CellValueResolver resolver) {
        // TODO: return the textual representation of the computed value
        return getContentText();
    }
}
