package org.upc.model;

import org.upc.exceptions.CircularDependencyException;
import org.upc.exceptions.FormulaSyntaxException;
import org.upc.exceptions.NonNumericOperandException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpreadsheetTest {
    private static final CellCoordinate A1 = new CellCoordinate("A", 1);
    private static final CellCoordinate A2 = new CellCoordinate("A", 2);
    private static final CellCoordinate A3 = new CellCoordinate("A", 3);
    private static final CellCoordinate A4 = new CellCoordinate("A", 4);
    private static final CellCoordinate B1 = new CellCoordinate("B", 1);
    private static final CellCoordinate C1 = new CellCoordinate("C", 1);
    private static final CellCoordinate C3 = new CellCoordinate("C", 3);
    private static final CellCoordinate D1 = new CellCoordinate("D", 1);

    private final Spreadsheet spreadsheet = new Spreadsheet();

    @Test
    void startsEmpty() {
        assertTrue(spreadsheet.isEmpty());
        assertEquals(new SheetBounds(0, 0), spreadsheet.getBounds());
        assertTrue(spreadsheet.getCellContent(A1).isEmpty());
        assertEquals("", spreadsheet.getCellValueAsString(A1));
        assertEquals(0, spreadsheet.getCellValueAsDouble(A1));
    }

    @Test
    void readsNumbersAndText() {
        spreadsheet.setCellContent(A1, "42");
        spreadsheet.setCellContent(A2, "hello");

        assertEquals(42, spreadsheet.getCellValueAsDouble(A1));
        assertEquals("42", spreadsheet.getCellValueAsString(A1));
        assertEquals("hello", spreadsheet.getCellValueAsString(A2));
        assertThrows(NonNumericOperandException.class, () -> spreadsheet.getCellValueAsDouble(A2));
    }

    @Test
    void blankContentClearsCell() {
        spreadsheet.setCellContent(A1, "1");

        spreadsheet.setCellContent(A1, "   ");

        assertTrue(spreadsheet.isEmpty());
        assertEquals("", spreadsheet.getCellValueAsString(A1));
    }

    @Test
    void computesFormulasAndUpdatesDependents() {
        spreadsheet.setCellContent(A1, "1");
        spreadsheet.setCellContent(A2, "=A1+1");
        spreadsheet.setCellContent(A3, "=SUMA(A1:A2)");

        assertEquals(1, spreadsheet.getCellValueAsDouble(A1));
        assertEquals(2, spreadsheet.getCellValueAsDouble(A2));
        assertEquals(3, spreadsheet.getCellValueAsDouble(A3));

        spreadsheet.setCellContent(A1, "10");

        assertEquals(11, spreadsheet.getCellValueAsDouble(A2));
        assertEquals(21, spreadsheet.getCellValueAsDouble(A3));
    }

    @Test
    void updatesDiamondDependencies() {
        spreadsheet.setCellContent(A1, "2");
        spreadsheet.setCellContent(B1, "=A1*2");
        spreadsheet.setCellContent(C1, "=A1*3");
        spreadsheet.setCellContent(D1, "=B1+C1");

        assertEquals(10, spreadsheet.getCellValueAsDouble(D1));

        spreadsheet.setCellContent(A1, "3");

        assertEquals(6, spreadsheet.getCellValueAsDouble(B1));
        assertEquals(9, spreadsheet.getCellValueAsDouble(C1));
        assertEquals(15, spreadsheet.getCellValueAsDouble(D1));
    }

    @Test
    void reusesComputedValuesWithinWideDependencies() {
        spreadsheet.setCellContent(A1, "1");
        String previous = "A1";
        for (int column = 2; column <= 20; column++) {
            String label = CellCoordinate.columnLabel(column) + "1";
            spreadsheet.setCellContent(new CellCoordinate(CellCoordinate.columnLabel(column), 1),
                    "=" + previous + "+" + previous);
            previous = label;
        }

        assertEquals(Math.pow(2, 19), spreadsheet.getCellValueAsDouble(new CellCoordinate("T", 1)));
    }

    @Test
    void updatesLongDependencyChains() {
        spreadsheet.setCellContent(A1, "1");
        for (int row = 2; row <= 100; row++) {
            spreadsheet.setCellContent(new CellCoordinate("A", row), "=A" + (row - 1) + "+1");
        }

        assertEquals(100, spreadsheet.getCellValueAsDouble(new CellCoordinate("A", 100)));

        spreadsheet.setCellContent(A1, "10");

        assertEquals(109, spreadsheet.getCellValueAsDouble(new CellCoordinate("A", 100)));
    }

    @Test
    void rejectsInvalidFormulaWithoutChangingTheCell() {
        spreadsheet.setCellContent(A1, "1");

        assertThrows(FormulaSyntaxException.class, () -> spreadsheet.setCellContent(A1, "=1+"));

        assertEquals(1, spreadsheet.getCellValueAsDouble(A1));
    }

    @Test
    void rejectsDirectCircularDependency() {
        spreadsheet.setCellContent(A1, "1");

        assertThrows(CircularDependencyException.class, () -> spreadsheet.setCellContent(A1, "=A1+1"));

        assertEquals(1, spreadsheet.getCellValueAsDouble(A1));
    }

    @Test
    void rejectsIndirectCircularDependency() {
        spreadsheet.setCellContent(A1, "1");
        spreadsheet.setCellContent(B1, "=A1+1");

        assertThrows(CircularDependencyException.class, () -> spreadsheet.setCellContent(A1, "=B1+1"));

        assertEquals(1, spreadsheet.getCellValueAsDouble(A1));
        assertEquals(2, spreadsheet.getCellValueAsDouble(B1));
    }

    @Test
    void rejectsCircularDependencyThroughSeveralCells() {
        spreadsheet.setCellContent(A1, "=A2+1");
        spreadsheet.setCellContent(A2, "=A3+1");

        assertThrows(CircularDependencyException.class, () -> spreadsheet.setCellContent(A3, "=A1+1"));

        assertTrue(spreadsheet.getCellContent(A3).isEmpty());
    }

    @Test
    void replacingContentRemovesOldDependencies() {
        spreadsheet.setCellContent(A1, "1");
        spreadsheet.setCellContent(B1, "=A1+1");
        assertEquals(2, spreadsheet.getCellValueAsDouble(B1));

        spreadsheet.setCellContent(B1, "5");
        spreadsheet.setCellContent(A1, "100");

        assertEquals(5, spreadsheet.getCellValueAsDouble(B1));
    }

    @Test
    void deletingCellRecalculatesDependents() {
        spreadsheet.setCellContent(A1, "5");
        spreadsheet.setCellContent(B1, "=A1+1");

        spreadsheet.clearCell(A1);

        assertEquals(1, spreadsheet.getCellValueAsDouble(B1));
    }

    @Test
    void recoversFromFormulaErrors() {
        spreadsheet.setCellContent(A1, "text");
        spreadsheet.setCellContent(B1, "=A1+1");

        assertThrows(NonNumericOperandException.class, () -> spreadsheet.getCellValueAsDouble(B1));

        spreadsheet.setCellContent(A1, "2");

        assertEquals(3, spreadsheet.getCellValueAsDouble(B1));
    }

    @Test
    void missingCellsCountAsZero() {
        spreadsheet.setCellContent(A1, "=Z99+1");

        assertEquals(1, spreadsheet.getCellValueAsDouble(A1));
    }

    @Test
    void treatsNonFiniteTextAsText() {
        spreadsheet.setCellContent(A1, "NaN");
        spreadsheet.setCellContent(A2, "Infinity");

        assertEquals("NaN", spreadsheet.getCellValueAsString(A1));
        assertEquals("Infinity", spreadsheet.getCellValueAsString(A2));
        assertThrows(NonNumericOperandException.class, () -> spreadsheet.getCellValueAsDouble(A1));
        assertThrows(NonNumericOperandException.class, () -> spreadsheet.getCellValueAsDouble(A2));
    }

    @Test
    void acceptsCommonNumericTextFormats() {
        spreadsheet.setCellContent(A1, "1e3");
        spreadsheet.setCellContent(A2, "-.5");
        spreadsheet.setCellContent(A3, "1.");

        assertEquals(1000, spreadsheet.getCellValueAsDouble(A1));
        assertEquals(-0.5, spreadsheet.getCellValueAsDouble(A2));
        assertEquals(1, spreadsheet.getCellValueAsDouble(A3));
    }

    @Test
    void tracksBoundsAndUpdatesThemWhenCellsAreRemoved() {
        spreadsheet.setCellContent(A1, "1");
        spreadsheet.setCellContent(C3, "3");

        assertEquals(new SheetBounds(3, 3), spreadsheet.getBounds());

        spreadsheet.clearCell(C3);

        assertEquals(new SheetBounds(1, 1), spreadsheet.getBounds());
    }

    @Test
    void exposesCellContent() {
        spreadsheet.setCellContent(A1, "hello");

        assertEquals("hello", spreadsheet.getCellContent(A1).orElseThrow().getContentText());
        assertTrue(spreadsheet.getCellContent(A4).isEmpty());
    }
}
