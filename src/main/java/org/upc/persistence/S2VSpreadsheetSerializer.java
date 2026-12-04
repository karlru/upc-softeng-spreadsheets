package org.upc.persistence;

import org.upc.exceptions.CircularDependencyException;
import org.upc.exceptions.FormulaSyntaxException;
import org.upc.exceptions.SpreadsheetFileException;
import org.upc.model.CellCoordinate;
import org.upc.model.SheetBounds;
import org.upc.model.Spreadsheet;
import org.upc.model.content.CellContent;
import org.upc.model.content.InvalidFormulaContent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class S2VSpreadsheetSerializer implements SpreadsheetSerializer {
    private static final char CELL_SEPARATOR = ';';
    private static final char FORMULA_ARGUMENT_SEPARATOR = ';';
    private static final char STORED_FORMULA_ARGUMENT_SEPARATOR = ',';

    @Override
    public void save(Spreadsheet spreadsheet, Path file) {
        List<String> lines = serialize(spreadsheet);

        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (AccessDeniedException e) {
            throw new SpreadsheetFileException("Cannot open " + file + ": permission denied", e);
        } catch (IOException e) {
            throw new SpreadsheetFileException("Cannot open " + file + ": unknown problem", e);
        }
    }

    @Override
    public Spreadsheet load(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (AccessDeniedException e) {
            throw new SpreadsheetFileException("Cannot open " + file + ": permission denied", e);
        } catch (NoSuchFileException e) {
            throw new SpreadsheetFileException("Cannot open " + file + ": no such file", e);
        } catch (IOException e) {
            throw new SpreadsheetFileException("Cannot open " + file + ": unknown problem", e);
        }

        try {
            return deserialize(lines);
        } catch (SpreadsheetFileException e) {
            throw new SpreadsheetFileException(file + ": " + e.getMessage(), e);
        }
    }

    public List<String> serialize(Spreadsheet spreadsheet) {
        List<String> lines = new ArrayList<>();
        SheetBounds bounds = spreadsheet.getBounds();

        for (int row = 1; row <= bounds.maxRow(); row++) {
            List<String> columnContents = new ArrayList<>();
            int lastNonEmptyColumn = 0;

            for (int column = 1; column <= bounds.maxColumn(); column++) {
                CellCoordinate coordinate = new CellCoordinate(CellCoordinate.columnLabel(column), row);
                CellContent content = spreadsheet.getCellContent(coordinate).orElse(null);
                if (content == null) {
                    columnContents.add(null);
                } else {
                    columnContents.add(toStoredField(content.getContentText()));
                    lastNonEmptyColumn = column;
                }
            }

            StringBuilder line = new StringBuilder();

            for (int column = 0; column < lastNonEmptyColumn; column++) {
                if (column > 0) {
                    line.append(CELL_SEPARATOR);
                }
                String content = columnContents.get(column);
                line.append(content == null ? "" : content);
            }

            lines.add(line.toString());
        }

        return lines;
    }

    public Spreadsheet deserialize(List<String> lines) {
        Spreadsheet spreadsheet = new Spreadsheet();

        int lineCount = lines.size();

        for (int rowIndex = 1; rowIndex <= lineCount; rowIndex++) {
            String[] columns = lines.get(rowIndex - 1).split(String.valueOf(CELL_SEPARATOR), -1);

            for (int columnIndex = 1; columnIndex <= columns.length; columnIndex++) {
                String field = columns[columnIndex - 1];
                if (field.isEmpty()) {
                    continue;
                }

                field = fromStoredField(field);

                CellCoordinate coordinate = new CellCoordinate(CellCoordinate.columnLabel(columnIndex), rowIndex);
                try {
                    spreadsheet.setCellContent(coordinate, field);
                } catch (FormulaSyntaxException | CircularDependencyException e) {
                    spreadsheet.setCellContent(coordinate, new InvalidFormulaContent(field, e));
                }
            }
        }

        return spreadsheet;
    }

    private static boolean isFormula(String contentText) {
        return contentText.trim().startsWith("=");
    }

    private static String toStoredField(String contentText) {
        if (isFormula(contentText)) {
            return contentText.replace(FORMULA_ARGUMENT_SEPARATOR, STORED_FORMULA_ARGUMENT_SEPARATOR);
        }
        return contentText;
    }

    private static String fromStoredField(String field) {
        if (isFormula(field)) {
            return field.replace(STORED_FORMULA_ARGUMENT_SEPARATOR, FORMULA_ARGUMENT_SEPARATOR);
        }
        return field;
    }
}
