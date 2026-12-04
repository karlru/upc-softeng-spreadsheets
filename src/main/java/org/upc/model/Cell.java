package org.upc.model;

import org.upc.model.content.CellContent;

public final class Cell {
    private final CellCoordinate coordinate;
    private CellContent content;

    Cell(CellCoordinate coordinate, CellContent content) {
        this.coordinate = coordinate;
        this.content = content;
    }

    public CellCoordinate getCoordinate() {
        return coordinate;
    }

    public CellContent getContent() {
        return content;
    }

    void setContent(CellContent content) {
        this.content = content;
        content.invalidate();
    }

    void invalidate() {
        content.invalidate();
    }
}
