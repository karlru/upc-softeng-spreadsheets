package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.Set;

public record CellReference(CellCoordinate coordinate) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        into.add(coordinate);
    }
}
