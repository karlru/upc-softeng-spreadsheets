package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.Set;

public record Negation(FormulaExpr operand) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        operand.collectDependencies(into);
    }
}
