package org.upc.formula;

import org.upc.formula.operator.Operator;
import org.upc.model.CellCoordinate;

import java.util.Set;

public record BinaryOperation(Operator operator, FormulaExpr left, FormulaExpr right) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        left.collectDependencies(into);
        right.collectDependencies(into);
    }
}
