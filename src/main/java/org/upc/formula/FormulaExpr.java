package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.Set;

public interface FormulaExpr {
    void collectDependencies(Set<CellCoordinate> into);
}
