package org.upc.formula.operator;

import org.upc.exceptions.DivisionByZeroException;

public final class Division implements Operator {
    @Override
    public double apply(double left, double right) {
        if (right == 0) {
            throw new DivisionByZeroException("Division by zero");
        }
        return left / right;
    }
}
