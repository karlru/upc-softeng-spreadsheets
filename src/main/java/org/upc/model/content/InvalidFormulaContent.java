package org.upc.model.content;

import org.upc.exceptions.FormulaSyntaxException;
import org.upc.model.CellValueResolver;

public final class InvalidFormulaContent extends CellContent {
    private final FormulaSyntaxException error;

    public InvalidFormulaContent(String formulaText, FormulaSyntaxException error) {
        super(formulaText);
        this.error = error;
    }

    public FormulaSyntaxException getError() {
        return error;
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        throw error;
    }

    @Override
    public String getValueAsString(CellValueResolver resolver) {
        throw error;
    }
}
