package org.upc.formula.argument;

import org.upc.formula.expression.FormulaExpr;
import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.List;
import java.util.Set;

public record ValueArgument(FormulaExpr expression) implements Argument {
    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        expression.collectDependencies(into);
    }

    @Override
    public void evaluate(CellValueResolver resolver, List<Double> values) {
        values.add(expression.evaluate(resolver));
    }
}
