package org.upc.model.content;

import org.upc.model.CellValueResolver;

import java.util.regex.Pattern;

public final class NumericContent extends CellContent {
    private static final Pattern NUMERIC_TEXT = Pattern.compile("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)(?:[eE][+-]?\\d+)?");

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
        return NUMERIC_TEXT.matcher(text).matches();
    }
}
