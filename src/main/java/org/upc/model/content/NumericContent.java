package org.upc.model.content;

import org.upc.model.CellValueResolver;

public final class NumericContent extends CellContent {
    private final double value;

    public NumericContent(double value) {
        super(format(value));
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
        } catch(NumberFormatException e){
            return false;
        }
    }

    private static String format(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Numeric content must be finite: " + value);
        }
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }
}
