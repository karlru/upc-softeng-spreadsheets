package org.upc.formula;

import org.upc.model.CellCoordinate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CellRangeTest {
    private static final CellCoordinate A1 = new CellCoordinate("A", 1);
    private static final CellCoordinate A5 = new CellCoordinate("A", 5);
    private static final CellCoordinate B1 = new CellCoordinate("B", 1);
    private static final CellCoordinate B3 = new CellCoordinate("B", 3);

    @Test
    void listsAllCellsInReadingOrder() {
        CellRange range = new CellRange(A1, B3);

        assertEquals(List.of(A1, new CellCoordinate("A", 2), new CellCoordinate("A", 3), B1, new CellCoordinate("B", 2), B3),
                range.cells());
        assertEquals(6, range.size());
    }

    @Test
    void rejectsRangeWhoseStartIsBelowItsEnd() {
        assertThrows(IllegalArgumentException.class, () -> new CellRange(A5, B1));
    }

    @Test
    void rejectsRangeWhoseStartIsRightOfItsEnd() {
        assertThrows(IllegalArgumentException.class, () -> new CellRange(B1, A1));
    }
}
