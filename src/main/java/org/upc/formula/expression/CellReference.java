package org.upc.formula.expression;

import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.Set;

public record CellReference(CellCoordinate coordinate) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        into.add(coordinate);
    }

    @Override
    public double evaluate(CellValueResolver resolver) {
        return resolver.getCellValueAsDouble(coordinate);
    }
}
