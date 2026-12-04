package org.upc.formula.expression;

import org.upc.formula.operator.Operator;
import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.Set;

public record BinaryOperation(Operator operator, FormulaExpr left, FormulaExpr right) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        left.collectDependencies(into);
        right.collectDependencies(into);
    }

    @Override
    public double evaluate(CellValueResolver resolver) {
        return operator.apply(left.evaluate(resolver), right.evaluate(resolver));
    }
}
