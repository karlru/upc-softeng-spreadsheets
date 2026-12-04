package org.upc.formula.argument;

import org.upc.formula.CellRange;
import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.List;
import java.util.Set;

public record RangeArgument(CellRange range) implements Argument {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        into.addAll(range.cells());
    }

    @Override
    public void evaluate(CellValueResolver resolver, List<Double> values) {
        for (CellCoordinate coordinate : range.cells()) {
            values.add(resolver.getCellValueAsDouble(coordinate));
        }
    }
}
