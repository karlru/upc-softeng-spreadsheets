package org.upc.model;

import org.upc.exceptions.CircularDependencyException;
import org.upc.model.content.CellContent;
import org.upc.model.content.CellContentFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        // An empty cell counts as 0, also inside ranges
        return cell == null ? 0 : cell.getContent().getValueAsDouble(this);
    }

    public void setCellContent(CellCoordinate coordinate, String content) {
        if (content == null || content.isBlank()) {
            updateCell(coordinate, null);
            return;
        }
        updateCell(coordinate, contentFactory.create(content));
    }

    public void setCellContent(CellCoordinate coordinate, CellContent newContent) {
        updateCell(coordinate, newContent);
    }

    private void updateCell(CellCoordinate coordinate, CellContent newContent) {
        validateChange(coordinate, newContent);

        // From here on the change cannot fail, it is only applied
        if (newContent == null) {
            cells.remove(coordinate);
            maxRow = findMaxRow();
            maxColumn = findMaxColumn();
            return;
        }

        Cell cell = cells.get(coordinate);
        if (cell == null) {
            cells.put(coordinate, new Cell(newContent));
        } else {
            cell.setContent(newContent);
        }

        maxRow = Math.max(maxRow, coordinate.row());
        maxColumn = Math.max(maxColumn, coordinate.columnIndex());
    }

    private void validateChange(CellCoordinate coordinate, CellContent newContent) {
        if (newContent == null) {
            return;
        }
        for (CellCoordinate dependency : newContent.getDependencies()) {
            // Try to create a path from the dependencies to the cell
            // If that path exists, we have a loop and raise an error
            List<String> path = pathTo(dependency, coordinate, new HashSet<>());
            if (path != null) {
                List<String> cycle = new ArrayList<>();
                cycle.add(coordinate.label());
                cycle.addAll(path);
                throw new CircularDependencyException(cycle);
            }
        }
    }

    private List<String> pathTo(CellCoordinate from, CellCoordinate target, Set<CellCoordinate> visited) {
        // Recursively create the path from one cell to another
        if (from.equals(target)) {
            List<String> path = new ArrayList<>();
            path.add(target.label());
            return path;
        }
        if (!visited.add(from)) {
            return null;
        }

        CellContent content = getCellContent(from);
        if (content == null) {
            return null;
        }
        for (CellCoordinate next : content.getDependencies()) {
            List<String> path = pathTo(next, target, visited);
            if (path != null) {
                path.addFirst(from.label());
                return path;
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return cells.isEmpty();
    }
}
