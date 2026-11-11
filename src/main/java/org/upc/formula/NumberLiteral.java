package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.Set;

public record NumberLiteral(double value) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        // A number does not depend on any cell.
    }
}
