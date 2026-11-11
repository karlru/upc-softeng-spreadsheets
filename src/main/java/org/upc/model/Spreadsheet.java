package org.upc.model;

import org.upc.model.content.CellContent;
import org.upc.model.content.CellContentFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Spreadsheet implements CellValueResolver {
    private final Map<CellCoordinate, Cell> cells;
    private final CellContentFactory contentFactory = new CellContentFactory();

    private int maxRow;
    private int maxColumn;

    public Spreadsheet() {
        cells = new HashMap<>();
        maxRow = 0;
        maxColumn = 0;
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

    public CellContent getCellContent(CellCoordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? null : cell.getContent();
    }

    public String getCellValueAsString(CellCoordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? "" : cell.getContent().getValueAsString(this);
    }

    @Override
    public double getCellValueAsDouble(CellCoordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? 0 : cell.getContent().getValueAsDouble(this);
    }

    public void setCellContent(CellCoordinate coordinate, String content) {
        if (content == null || content.isBlank()) {
            clearCell(coordinate);
            return;
        }

        // Prepare the content to be set

        // TODO: check for circular dependencies and reject modification if present
        setCellContent(coordinate, contentFactory.create(content));
    }

    public void setCellContent(CellCoordinate coordinate, CellContent newContent) {
        Objects.requireNonNull(newContent, "content");
        Cell cell = cells.get(coordinate);
        if (cell == null) {
            cells.put(coordinate, new Cell(newContent));
        } else {
            cell.setContent(newContent);
        }

        maxRow = Math.max(maxRow, coordinate.row());
        maxColumn = Math.max(maxColumn, coordinate.columnIndex());
    }

    private void clearCell(CellCoordinate coordinate) {
        cells.remove(coordinate);
        maxRow = findMaxRow();
        maxColumn = findMaxColumn();
    }

    public boolean isEmpty() {
        return cells.isEmpty();
    }
}
