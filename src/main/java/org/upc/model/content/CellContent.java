package org.upc.model.content;

import org.upc.exceptions.NonFiniteResultException;
import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.Set;

public abstract class CellContent {
    private final String contentText;

    protected CellContent(String contentText) {
        this.contentText = contentText;
    }

    public String getContentText() {
        return contentText;
    }

    public Set<CellCoordinate> getDependencies() {
        return Set.of();
    }

    public boolean isFormula() {
        return false;
    }

    public void invalidate() {}

    public abstract double getValueAsDouble(CellValueResolver resolver);

    public String getValueAsString(CellValueResolver resolver) {
        return contentText;
    }

    protected static String formatNumber(double value) {
        if (!Double.isFinite(value)) {
            throw new NonFiniteResultException("Not a finite number: " + value);
        }
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return Long.toString((long) value);
        }
        return Double.toString(value);
    }
}
