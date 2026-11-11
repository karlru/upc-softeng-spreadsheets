package org.upc.model;

import org.upc.model.content.CellContent;

public class Cell {
    private CellContent content;

    public Cell(CellContent content) {
        this.content = content;
    }

    public CellContent getContent() {
        return content;
    }

    protected void setContent(CellContent content) {
        this.content = content;
    }
}
