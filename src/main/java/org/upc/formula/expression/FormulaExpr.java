package org.upc.formula.expression;

import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.Set;

public interface FormulaExpr {
    void collectDependencies(Set<CellCoordinate> into);

    double evaluate(CellValueResolver resolver);
}
