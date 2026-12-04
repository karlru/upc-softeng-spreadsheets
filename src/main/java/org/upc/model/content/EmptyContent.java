package org.upc.model.content;

import org.upc.model.CellValueResolver;

public final class EmptyContent extends CellContent {
    public static final EmptyContent INSTANCE = new EmptyContent();

    private EmptyContent() {
        super("");
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        return 0;
    }

    @Override
    public String getValueAsString(CellValueResolver resolver) {
        return "";
    }
}
