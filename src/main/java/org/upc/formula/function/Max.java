package org.upc.formula.function;

import java.util.List;

public final class Max implements Function {
    @Override
    public double apply(List<Double> values) {
        double max = values.get(0);
        for (double value : values) {
            max = Math.max(max, value);
        }
        return max;
    }
}
