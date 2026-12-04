package org.upc.formula.expression;

import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.Set;

public record Negation(FormulaExpr operand) implements FormulaExpr {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        operand.collectDependencies(into);
    }

    @Override
    public double evaluate(CellValueResolver resolver) {
        return -operand.evaluate(resolver);
    }
}
