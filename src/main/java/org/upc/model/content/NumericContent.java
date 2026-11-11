package org.upc.model.content;

import org.upc.model.CellValueResolver;

public final class NumericContent extends CellContent {
    private final double value;

    public NumericContent(double value) {
        super(formatNumber(value));
        this.value = value;
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        return value;
    }

    public static boolean isNumericText(String text) {
        try {
            Double.parseDouble(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
