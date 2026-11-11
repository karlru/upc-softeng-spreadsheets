package org.upc.formula.function;

import java.util.List;

public final class Average implements Function {
    @Override
    public double apply(List<Double> values) {
        double sum = 0;
        for (double value : values) {
            sum += value;
        }
        return sum / values.size();
    }
}
