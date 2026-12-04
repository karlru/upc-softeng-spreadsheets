package org.upc.formula.argument;

import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.List;
import java.util.Set;

// One argument of a function
public interface Argument {
    void collectDependencies(Set<CellCoordinate> into);

    void evaluate(CellValueResolver resolver, List<Double> values);
}
