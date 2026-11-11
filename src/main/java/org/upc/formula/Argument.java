package org.upc.formula;

import org.upc.model.CellCoordinate;

import java.util.Set;

// One argument of a function
public interface Argument {
    void collectDependencies(Set<CellCoordinate> into);
}
