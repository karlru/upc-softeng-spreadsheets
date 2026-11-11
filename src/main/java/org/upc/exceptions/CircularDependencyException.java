package org.upc.exceptions;

import java.util.List;

public final class CircularDependencyException extends CellValueException {
    private final List<String> cycle;

    public CircularDependencyException(List<String> cycle) {
        super("Circular dependency: " + String.join(" -> ", cycle));
        this.cycle = List.copyOf(cycle);
    }

    public List<String> getCycle() {
        return cycle;
    }
}
