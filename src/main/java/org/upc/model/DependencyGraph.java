package org.upc.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class DependencyGraph {
    private final Map<CellCoordinate, Set<CellCoordinate>> dependencies = new HashMap<>();
    private final Map<CellCoordinate, Set<CellCoordinate>> dependents = new HashMap<>();

    public void setDependencies(CellCoordinate cell, Set<CellCoordinate> newDependencies) {
        remove(cell);
        if (newDependencies.isEmpty()) {
            return;
        }
        dependencies.put(cell, Set.copyOf(newDependencies));
        for (CellCoordinate dependency : newDependencies) {
            dependents.computeIfAbsent(dependency, key -> new HashSet<>()).add(cell);
        }
    }

    public void remove(CellCoordinate cell) {
        Set<CellCoordinate> oldDependencies = dependencies.remove(cell);
        if (oldDependencies == null) {
            return;
        }
        for (CellCoordinate dependency : oldDependencies) {
            Set<CellCoordinate> cells = dependents.get(dependency);
            if (cells == null) {
                continue;
            }
            cells.remove(cell);
            if (cells.isEmpty()) {
                dependents.remove(dependency);
            }
        }
    }

    public Optional<List<CellCoordinate>> cycleIfAdded(CellCoordinate cell, Set<CellCoordinate> newDependencies) {
        for (CellCoordinate dependency : newDependencies) {
            Optional<List<CellCoordinate>> path = pathBetween(dependency, cell);
            if (path.isEmpty()) {
                continue;
            }
            List<CellCoordinate> cycle = new ArrayList<>();
            cycle.add(cell);
            cycle.addAll(path.get());
            return Optional.of(cycle);
        }
        return Optional.empty();
    }

    public Optional<List<CellCoordinate>> pathBetween(CellCoordinate from, CellCoordinate to) {
        if (from.equals(to)) {
            return Optional.of(List.of(to));
        }

        Map<CellCoordinate, CellCoordinate> parent = new HashMap<>();
        Deque<CellCoordinate> queue = new ArrayDeque<>();
        parent.put(from, null);
        queue.add(from);

        while (!queue.isEmpty()) {
            CellCoordinate current = queue.remove();
            for (CellCoordinate next : dependenciesOf(current)) {
                if (parent.containsKey(next)) {
                    continue;
                }
                parent.put(next, current);
                if (next.equals(to)) {
                    return Optional.of(reconstructPath(parent, to));
                }
                queue.add(next);
            }
        }
        return Optional.empty();
    }

    public Set<CellCoordinate> dependentsTransitivelyOf(CellCoordinate cell) {
        Set<CellCoordinate> result = new LinkedHashSet<>();
        Set<CellCoordinate> visited = new HashSet<>();
        Deque<CellCoordinate> queue = new ArrayDeque<>();

        visited.add(cell);
        queue.add(cell);

        while (!queue.isEmpty()) {
            CellCoordinate current = queue.remove();
            for (CellCoordinate dependent : dependentsOf(current)) {
                if (!visited.add(dependent)) {
                    continue;
                }
                result.add(dependent);
                queue.add(dependent);
            }
        }
        return result;
    }

    public List<CellCoordinate> topologicalOrder(Set<CellCoordinate> cells) {
        Map<CellCoordinate, Integer> inDegree = new HashMap<>();
        for (CellCoordinate cell : cells) {
            inDegree.put(cell, 0);
        }

        for (CellCoordinate cell : cells) {
            for (CellCoordinate dependency : dependenciesOf(cell)) {
                if (cells.contains(dependency)) {
                    inDegree.merge(cell, 1, Integer::sum);
                }
            }
        }

        Deque<CellCoordinate> queue = new ArrayDeque<>();
        for (Map.Entry<CellCoordinate, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<CellCoordinate> order = new ArrayList<>(cells.size());
        while (!queue.isEmpty()) {
            CellCoordinate current = queue.remove();
            order.add(current);
            for (CellCoordinate dependent : dependentsOf(current)) {
                if (!inDegree.containsKey(dependent)) {
                    continue;
                }
                int remaining = inDegree.merge(dependent, -1, Integer::sum);
                if (remaining == 0) {
                    queue.add(dependent);
                }
            }
        }

        // A cycle should have been rejected earlier; keep the remaining cells for safety.
        if (order.size() < cells.size()) {
            for (CellCoordinate cell : cells) {
                if (!order.contains(cell)) {
                    order.add(cell);
                }
            }
        }
        return order;
    }

    private Set<CellCoordinate> dependenciesOf(CellCoordinate cell) {
        return dependencies.getOrDefault(cell, Collections.emptySet());
    }

    private Set<CellCoordinate> dependentsOf(CellCoordinate cell) {
        return dependents.getOrDefault(cell, Collections.emptySet());
    }

    private List<CellCoordinate> reconstructPath(Map<CellCoordinate, CellCoordinate> parent, CellCoordinate to) {
        List<CellCoordinate> path = new ArrayList<>();
        for (CellCoordinate current = to; current != null; current = parent.get(current)) {
            path.add(current);
        }
        Collections.reverse(path);
        return path;
    }
}
