package org.upc.persistence;

import org.upc.exceptions.FormulaSyntaxException;
import org.upc.model.CellCoordinate;
import org.upc.model.Spreadsheet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class S2VSpreadsheetSerializerTest {
    private static final CellCoordinate A1 = new CellCoordinate("A", 1);
    private static final CellCoordinate A2 = new CellCoordinate("A", 2);
    private static final CellCoordinate A3 = new CellCoordinate("A", 3);
    private static final CellCoordinate B1 = new CellCoordinate("B", 1);

    private final S2VSpreadsheetSerializer serializer = new S2VSpreadsheetSerializer();

    @TempDir
    Path directory;

    @Test
    void savesAndLoadsSpreadsheet() {
        Spreadsheet spreadsheet = new Spreadsheet();
        spreadsheet.setCellContent(A1, "1");
        spreadsheet.setCellContent(A2, "2");
        spreadsheet.setCellContent(A3, "=SUMA(A1:A2)");
        spreadsheet.setCellContent(B1, "label");

        Path file = directory.resolve("spreadsheet.ssv");
        serializer.save(spreadsheet, file);
        Spreadsheet loaded = serializer.load(file);

        assertEquals("1", loaded.getCellValueAsString(A1));
        assertEquals("2", loaded.getCellValueAsString(A2));
        assertEquals("3", loaded.getCellValueAsString(A3));
        assertEquals("label", loaded.getCellValueAsString(B1));
    }

    @Test
    void convertsSemicolonsInFormulasWhenSaving() {
        Spreadsheet spreadsheet = new Spreadsheet();
        spreadsheet.setCellContent(A1, "1");
        spreadsheet.setCellContent(A2, "2");
        spreadsheet.setCellContent(A3, "=SUMA(A1;A2)");

        List<String> lines = serializer.serialize(spreadsheet);

        assertEquals("=SUMA(A1,A2)", lines.get(2));
    }

    @Test
    void restoresSemicolonsInFormulasWhenLoading() {
        Spreadsheet loaded = serializer.deserialize(List.of("1", "2", "=SUMA(A1,A2)"));

        assertEquals("=SUMA(A1;A2)", loaded.getCellContent(A3).orElseThrow().getContentText());
        assertEquals(3, loaded.getCellValueAsDouble(A3));
    }

    @Test
    void keepsInvalidFormulasAsInvalidContent() {
        Spreadsheet loaded = serializer.deserialize(List.of("=1+", "2"));

        assertThrows(FormulaSyntaxException.class, () -> loaded.getCellValueAsString(A1));
        assertEquals("2", loaded.getCellValueAsString(A2));
    }

    @Test
    void recalculatesDependentsAfterLoading() {
        Spreadsheet loaded = serializer.deserialize(List.of("1", "=A1+1"));

        loaded.setCellContent(A1, "5");

        assertEquals(6, loaded.getCellValueAsDouble(A2));
    }

    @Test
    void preservesExistingFixture() throws IOException {
        Path fixture = Path.of("test.ssv");
        List<String> original = Files.readAllLines(fixture);

        Spreadsheet loaded = serializer.load(fixture);

        assertEquals(original, serializer.serialize(loaded));
    }

    @Test
    void trimsTrailingEmptyColumns() {
        Spreadsheet spreadsheet = new Spreadsheet();
        spreadsheet.setCellContent(A1, "1");

        assertEquals(List.of("1"), serializer.serialize(spreadsheet));
    }
}
