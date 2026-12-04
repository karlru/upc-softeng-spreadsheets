package org.upc.formula.expression;

import org.upc.formula.argument.Argument;
import org.upc.formula.function.Function;
import org.upc.model.CellCoordinate;
import org.upc.model.CellValueResolver;

import java.util.ArrayList;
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

    @Override
    public double evaluate(CellValueResolver resolver) {
        List<Double> values = new ArrayList<>();
        for (Argument argument : arguments) {
            argument.evaluate(resolver, values);
        }
        return function.apply(values);
    }
}
