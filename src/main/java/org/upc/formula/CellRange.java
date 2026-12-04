package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.ArrayList;
import java.util.List;

public record CellRange(CellCoordinate from, CellCoordinate to) {
    public CellRange {
        if (from.columnIndex() > to.columnIndex() || from.row() > to.row()) {
            throw new IllegalArgumentException("Range start must be above and to the left of its end");
        }
    }

    public int size() {
        return (to.columnIndex() - from.columnIndex() + 1) * (to.row() - from.row() + 1);
    }

    public List<CellCoordinate> cells() {
        List<CellCoordinate> cells = new ArrayList<>(size());
        for (int column = from.columnIndex(); column <= to.columnIndex(); column++) {
            String columnLabel = CellCoordinate.columnLabel(column);
            for (int row = from.row(); row <= to.row(); row++) {
                cells.add(new CellCoordinate(columnLabel, row));
            }
        }
        return cells;
    }
}
