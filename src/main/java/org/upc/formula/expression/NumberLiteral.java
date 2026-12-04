package org.upc.formula.expression;

import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.Set;

public record NumberLiteral(double value) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        // A number does not depend on any cell.
    }

    @Override
    public double evaluate(CellValueResolver resolver) {
        return value;
    }
}
