package org.upc.model;

import org.upc.exceptions.CircularDependencyException;
import org.upc.model.content.CellContent;
import org.upc.model.content.CellContentFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Spreadsheet {
    private final CellGrid grid;
    private final DependencyGraph dependencyGraph;
    private final CellContentFactory contentFactory;
    private final CellEvaluationService evaluationService;

    public Spreadsheet() {
        this(new CellContentFactory());
    }

    public Spreadsheet(CellContentFactory contentFactory) {
        this.contentFactory = Objects.requireNonNull(contentFactory);
        this.grid = new CellGrid();
        this.dependencyGraph = new DependencyGraph();
        this.evaluationService = new CellEvaluationService(grid);
    }

    public SheetBounds getBounds() {
        return grid.bounds();
    }

    public Optional<CellContent> getCellContent(CellCoordinate coordinate) {
        return grid.contentAt(coordinate);
    }

    public String getCellValueAsString(CellCoordinate coordinate) {
        return evaluationService.getCellValueAsString(coordinate);
    }

    public double getCellValueAsDouble(CellCoordinate coordinate) {
        return evaluationService.getCellValueAsDouble(coordinate);
    }

    public void setCellContent(CellCoordinate coordinate, String content) {
        if (content == null || content.isBlank()) {
            clearCell(coordinate);
            return;
        }
        setCellContent(coordinate, contentFactory.create(content));
    }

    public void setCellContent(CellCoordinate coordinate, CellContent newContent) {
        if (newContent == null) {
            clearCell(coordinate);
            return;
        }
        validateChange(coordinate, newContent);

        grid.put(coordinate, newContent);
        dependencyGraph.setDependencies(coordinate, newContent.getDependencies());
        recalculate(coordinate);
    }

    public void clearCell(CellCoordinate coordinate) {
        dependencyGraph.remove(coordinate);
        grid.remove(coordinate);
        recalculate(coordinate);
    }

    public boolean isEmpty() {
        return getBounds().isEmpty();
    }

    private void validateChange(CellCoordinate coordinate, CellContent newContent) {
        Optional<List<CellCoordinate>> cycle = dependencyGraph.cycleIfAdded(coordinate, newContent.getDependencies());
        if (cycle.isEmpty()) {
            return;
        }
        List<String> labels = new ArrayList<>();
        for (CellCoordinate cell : cycle.get()) {
            labels.add(cell.label());
        }
        throw new CircularDependencyException(labels);
    }

    private void recalculate(CellCoordinate changed) {
        Set<CellCoordinate> affected = new LinkedHashSet<>();
        affected.add(changed);
        affected.addAll(dependencyGraph.dependentsTransitivelyOf(changed));

        for (CellCoordinate coordinate : affected) {
            grid.find(coordinate).ifPresent(Cell::invalidate);
        }

        for (CellCoordinate coordinate : dependencyGraph.topologicalOrder(affected)) {
            grid.find(coordinate)
                    .filter(cell -> cell.getContent().isFormula())
                    .ifPresent(cell -> evaluationService.refresh(coordinate));
        }
    }
}
