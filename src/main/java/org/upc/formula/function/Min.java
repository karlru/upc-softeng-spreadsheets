package org.upc.formula.function;

import java.util.List;

public final class Min implements Function {
    @Override
    public double apply(List<Double> values) {
        double min = values.get(0);
        for (double value : values) {
            min = Math.min(min, value);
        }
        return min;
    }
}
