package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.Set;

public record RangeArgument(CellRange range) implements Argument {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        into.addAll(range.cells());
    }
}
