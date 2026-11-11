package org.upc.model.content;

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

    public abstract double getValueAsDouble(CellValueResolver resolver);

    public String getValueAsString(CellValueResolver resolver) {
        return contentText;
    }
}
