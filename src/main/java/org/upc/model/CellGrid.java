package org.upc.model;

import org.upc.model.content.CellContent;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class CellGrid {
    private final Map<CellCoordinate, Cell> cells = new HashMap<>();

    private int maxRow;
    private int maxColumn;

    public Optional<Cell> find(CellCoordinate coordinate) {
        return Optional.ofNullable(cells.get(coordinate));
    }

    public Optional<CellContent> contentAt(CellCoordinate coordinate) {
        return find(coordinate).map(Cell::getContent);
    }

    public void put(CellCoordinate coordinate, CellContent content) {
        Objects.requireNonNull(content);
        Cell cell = cells.get(coordinate);
        if (cell == null) {
            cells.put(coordinate, new Cell(coordinate, content));
        } else {
            cell.setContent(content);
        }
        maxRow = Math.max(maxRow, coordinate.row());
        maxColumn = Math.max(maxColumn, coordinate.columnIndex());
    }

    public void remove(CellCoordinate coordinate) {
        if (cells.remove(coordinate) == null) {
            return;
        }
        maxRow = findMaxRow();
        maxColumn = findMaxColumn();
    }

    public SheetBounds bounds() {
        return new SheetBounds(maxRow, maxColumn);
    }

    private int findMaxRow() {
        int max = 0;
        for (CellCoordinate coordinate : cells.keySet()) {
            max = Math.max(max, coordinate.row());
        }
        return max;
    }

    private int findMaxColumn() {
        int max = 0;
        for (CellCoordinate coordinate : cells.keySet()) {
            max = Math.max(max, coordinate.columnIndex());
        }
        return max;
    }
}
