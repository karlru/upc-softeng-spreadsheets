package org.upc.formula;

import org.upc.formula.function.Function;
import org.upc.model.CellCoordinate;

import java.util.List;
import java.util.Set;

public record FunctionCall(Function function, List<Argument> arguments) implements FormulaExpr {
    public FunctionCall {
        arguments = List.copyOf(arguments);
    }

    @Override
    public void collectDependencies(Set<CellCoordinate> into) {
        for (Argument argument : arguments) {
            argument.collectDependencies(into);
        }
    }
}
