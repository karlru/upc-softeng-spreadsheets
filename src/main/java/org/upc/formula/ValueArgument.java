package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.Set;

public record ValueArgument(FormulaExpr expression) implements Argument {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        expression.collectDependencies(into);
    }
}
