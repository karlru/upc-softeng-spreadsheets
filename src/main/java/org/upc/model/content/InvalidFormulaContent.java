package org.upc.model.content;

import org.upc.exceptions.CellValueException;
import org.upc.model.CellValueResolver;

public final class InvalidFormulaContent extends CellContent {
    private final CellValueException error;

    public InvalidFormulaContent(String formulaText, CellValueException error) {
        super(formulaText);
        this.error = error;
    }

    public CellValueException getError() {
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
