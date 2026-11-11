package org.upc.model.content;

import org.upc.exceptions.NonFiniteResultException;
import org.upc.formula.FormulaExpr;
import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.HashSet;
import java.util.Set;

public final class FormulaContent extends CellContent {
    private final FormulaExpr expression;
    private final Set<CellCoordinate> dependencies;

    public FormulaContent(String formulaText, FormulaExpr expression) {
        super(formulaText);
        this.expression = expression;

        Set<CellCoordinate> collected = new HashSet<>();
        expression.collectDependencies(collected);
        this.dependencies = Set.copyOf(collected);
    }

    @Override
    public Set<CellCoordinate> getDependencies() {
        return dependencies;
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        double value = expression.evaluate(resolver);
        if (!Double.isFinite(value)) {
            throw new NonFiniteResultException("The formula does not give a finite number: " + value);
        }
        return value;
    }

    @Override
    public String getValueAsString(CellValueResolver resolver) {
        return formatNumber(getValueAsDouble(resolver));
    }
}
