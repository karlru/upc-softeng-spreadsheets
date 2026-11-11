package org.upc.model.content;

import org.upc.model.CellValueResolver;

public abstract class CellContent {
    private final String contentText;

    protected CellContent(String contentText) {
        this.contentText = contentText;
    }

    public String getContentText() {
        return contentText;
    }

    public abstract double getValueAsDouble(CellValueResolver resolver);

    public String getValueAsString(CellValueResolver resolver) {
        return contentText;
    }
}
