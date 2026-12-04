package org.upc.model;

import org.upc.exceptions.CellValueException;
import org.upc.exceptions.CircularDependencyException;
import org.upc.model.content.CellContent;
import org.upc.model.content.EmptyContent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CellEvaluationService implements CellValueResolver {
    private final CellGrid grid;
    private final Set<CellCoordinate> inProgress = new HashSet<>();

    public CellEvaluationService(CellGrid grid) {
        this.grid = grid;
    }

    @Override
    public double getCellValueAsDouble(CellCoordinate coordinate) {
        CellContent content = contentAt(coordinate);
        enter(coordinate);
        try {
            return content.getValueAsDouble(this);
        } finally {
            inProgress.remove(coordinate);
        }
    }

    public String getCellValueAsString(CellCoordinate coordinate) {
        CellContent content = contentAt(coordinate);
        enter(coordinate);
        try {
            return content.getValueAsString(this);
        } finally {
            inProgress.remove(coordinate);
        }
    }

    public void refresh(CellCoordinate coordinate) {
        try {
            getCellValueAsDouble(coordinate);
        } catch (CellValueException ignored) {
            // The error is cached by the formula content.
        }
    }

    private CellContent contentAt(CellCoordinate coordinate) {
        return grid.contentAt(coordinate).orElse(EmptyContent.INSTANCE);
    }

    private void enter(CellCoordinate coordinate) {
        if (!inProgress.add(coordinate)) {
            throw new CircularDependencyException(List.of(coordinate.label(), coordinate.label()));
        }
    }
}
