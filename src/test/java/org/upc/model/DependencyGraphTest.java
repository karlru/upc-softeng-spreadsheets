package org.upc.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DependencyGraphTest {
    private static final CellCoordinate A1 = new CellCoordinate("A", 1);
    private static final CellCoordinate A2 = new CellCoordinate("A", 2);
    private static final CellCoordinate A3 = new CellCoordinate("A", 3);
    private static final CellCoordinate B1 = new CellCoordinate("B", 1);
    private static final CellCoordinate C1 = new CellCoordinate("C", 1);
    private static final CellCoordinate D1 = new CellCoordinate("D", 1);

    private final DependencyGraph graph = new DependencyGraph();

    @Test
    void findsDirectPath() {
        graph.setDependencies(A1, Set.of(A2));

        assertEquals(List.of(A1, A2), graph.pathBetween(A1, A2).orElseThrow());
    }

    @Test
    void findsIndirectPath() {
        graph.setDependencies(A1, Set.of(A2));
        graph.setDependencies(A2, Set.of(A3));

        assertEquals(List.of(A1, A2, A3), graph.pathBetween(A1, A3).orElseThrow());
    }

    @Test
    void findsPathFromCellToItself() {
        assertEquals(List.of(A1), graph.pathBetween(A1, A1).orElseThrow());
    }

    @Test
    void returnsEmptyWhenThereIsNoPath() {
        graph.setDependencies(A2, Set.of(A1));

        assertTrue(graph.pathBetween(B1, A2).isEmpty());
    }

    @Test
    void findsCycleThatWouldBeCreatedByNewDependencies() {
        graph.setDependencies(A2, Set.of(A1));
        graph.setDependencies(A3, Set.of(A2));

        assertEquals(List.of(A1, A3, A2, A1), graph.cycleIfAdded(A1, Set.of(A3)).orElseThrow());
        assertTrue(graph.cycleIfAdded(B1, Set.of(A3)).isEmpty());
    }

    @Test
    void collectsTransitiveDependents() {
        graph.setDependencies(A2, Set.of(A1));
        graph.setDependencies(A3, Set.of(A1));
        graph.setDependencies(B1, Set.of(A2));

        assertEquals(Set.of(A2, A3, B1), graph.dependentsTransitivelyOf(A1));
    }

    @Test
    void forgetsOldDependentsWhenDependenciesChange() {
        graph.setDependencies(A2, Set.of(A1));
        graph.setDependencies(A2, Set.of(B1));

        assertTrue(graph.dependentsTransitivelyOf(A1).isEmpty());
        assertEquals(Set.of(A2), graph.dependentsTransitivelyOf(B1));
    }

    @Test
    void forgetsDependentsWhenCellIsRemoved() {
        graph.setDependencies(A2, Set.of(A1));

        graph.remove(A2);

        assertTrue(graph.dependentsTransitivelyOf(A1).isEmpty());
    }

    @Test
    void sortsCellsSoThatDependenciesComeFirst() {
        graph.setDependencies(A2, Set.of(A1));
        graph.setDependencies(A3, Set.of(A2));
        graph.setDependencies(C1, Set.of(A1));
        graph.setDependencies(D1, Set.of(A2, C1));

        List<CellCoordinate> order = graph.topologicalOrder(Set.of(A1, A2, A3, C1, D1));

        assertTrue(order.indexOf(A1) < order.indexOf(A2));
        assertTrue(order.indexOf(A2) < order.indexOf(A3));
        assertTrue(order.indexOf(A1) < order.indexOf(C1));
        assertTrue(order.indexOf(A2) < order.indexOf(D1));
        assertTrue(order.indexOf(C1) < order.indexOf(D1));
    }
}
