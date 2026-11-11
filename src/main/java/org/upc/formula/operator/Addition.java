package org.upc.formula.operator;

public final class Addition implements Operator {
    @Override
    public double apply(double left, double right) {
        return left + right;
    }
}
