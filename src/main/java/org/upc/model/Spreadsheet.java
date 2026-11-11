package org.upc.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Spreadsheet {
    private final Map<CellCoordinate, Cell> cells;

    private int maxRow;
    private int maxColumn;

    public Spreadsheet() {
        cells = new HashMap<>();
        maxRow = 0;
        maxColumn = 0;
    }

    public Spreadsheet(Map<CellCoordinate, Cell> cells) {
        this.cells = cells;
        maxRow = findMaxRow();
        maxColumn = findMaxColumn();
    }

    private int findMaxRow() {
        int maxRow = 0;
        for (CellCoordinate coordinate : cells.keySet()) {
            maxRow = Math.max(maxRow, coordinate.row());
        }
        return maxRow;
    }

    private int findMaxColumn() {
        int maxColumn = 0;
        for (CellCoordinate coordinate : cells.keySet()) {
            maxColumn = Math.max(maxColumn, coordinate.columnIndex());
        }
        return maxColumn;
    }

    public int getMaxRow() {
        return maxRow;
    }

    public int getMaxColumn() {
        return maxColumn;
    }

    public Optional<String> getCellContent(CellCoordinate coordinate) {
        // Cells that were never set are not stored, so a missing cell means empty content.
        return Optional.ofNullable(cells.get(coordinate)).map(Cell::getContent);
    }

    public void setCellContent(CellCoordinate coordinate, String content) {
        if (content == null || content.isBlank()) {
            cells.remove(coordinate);
            maxRow = findMaxRow();
            maxColumn = findMaxColumn();
            return;
        }

        Cell cell = cells.get(coordinate);
        if (cell == null) {
            cells.put(coordinate, new Cell(content));
        } else {
            cell.setContent(content);
        }

        maxRow = Math.max(maxRow, coordinate.row());
        maxColumn = Math.max(maxColumn, coordinate.columnIndex());
    }

    public boolean isEmpty() {
        return cells.isEmpty();
    }
}
