package org.upc.model.content;

import org.upc.exceptions.CellValueException;
import org.upc.exceptions.NonFiniteResultException;
import org.upc.formula.expression.FormulaExpr;
import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.HashSet;
import java.util.Set;

public final class FormulaContent extends CellContent {
    private final FormulaExpr expression;
    private final Set<CellCoordinate> dependencies;

    private boolean computed;
    private double computedValue;
    private CellValueException computedError;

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
    public boolean isFormula() {
        return true;
    }

    @Override
    public void invalidate() {
        computed = false;
        computedError = null;
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        if (computed) {
            if (computedError != null) {
                throw computedError;
            }
            return computedValue;
        }

        try {
            double value = expression.evaluate(resolver);
            if (!Double.isFinite(value)) {
                throw new NonFiniteResultException("The formula does not give a finite number: " + value);
            }
            computedValue = value;
            computedError = null;
            computed = true;
            return value;
        } catch (CellValueException e) {
            computedError = e;
            computed = true;
            throw e;
        }
    }

    @Override
    public String getValueAsString(CellValueResolver resolver) {
        return formatNumber(getValueAsDouble(resolver));
    }
}
