package org.upc;

import org.upc.exceptions.CellValueException;
import org.upc.exceptions.SpreadsheetFileException;
import org.upc.model.CellCoordinate;
import org.upc.model.Spreadsheet;
import org.upc.model.content.CellContent;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    private static final String ERROR_PLACEHOLDER = "#ERROR";
    private static final Pattern COORDINATE_PATTERN = Pattern.compile("([A-Z]+)([0-9]+)");

    private static final Scanner scanner = new Scanner(System.in);
    private static final SpreadsheetSystem system = new SpreadsheetSystem();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            running = showStartMenu();
        }
        System.out.println("Goodbye!");
    }

    private static boolean showStartMenu() {
        System.out.println();
        System.out.println("=== Spreadsheets ===");
        System.out.println("1. Create new spreadsheet");
        System.out.println("2. Open spreadsheet");
        System.out.println("3. Quit");

        switch (readOption(1, 3)) {
            case 1:
                editSpreadsheet(new Spreadsheet(), "New spreadsheet", null);
                return true;
            case 2:
                openSpreadsheet();
                return true;
            default:
                return false;
        }
    }

    private static void editSpreadsheet(Spreadsheet spreadsheet, String title, Path file) {
        Path currentFile = file;
        boolean editing = true;
        while (editing) {
            System.out.println();
            System.out.println("=== " + title + " ===");
            System.out.println("1. Get cell value");
            System.out.println("2. Set cell value");
            System.out.println("3. Show whole spreadsheet");
            System.out.println("4. Save spreadsheet");
            System.out.println("5. Return to start");

            try {
                switch (readOption(1, 5)) {
                    case 1:
                        getCellValue(spreadsheet);
                        break;
                    case 2:
                        setCellValue(spreadsheet);
                        break;
                    case 3:
                        printSpreadsheet(spreadsheet);
                        break;
                    case 4:
                        currentFile = saveSpreadsheet(spreadsheet, currentFile);
                        break;
                    default:
                        editing = false;
                        break;
                }
            } catch (CellValueException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static void openSpreadsheet() {
        System.out.print("File to open: ");
        Path file = readPath(readLine());
        if (file == null) {
            return;
        }
        try {
            Spreadsheet spreadsheet = system.loadSpreadsheet(file);
            editSpreadsheet(spreadsheet, "Spreadsheet " + file, file);
        } catch (SpreadsheetFileException e) {
            System.out.println(e.getMessage());
        }
    }

    private static Path saveSpreadsheet(Spreadsheet spreadsheet, Path currentFile) {
        String defaultFile = currentFile == null ? "" : " [" + currentFile + "]";
        System.out.print("File to save to" + defaultFile + ": ");
        String input = readLine();

        Path file;
        if (input.isEmpty()) {
            if (currentFile == null) {
                System.out.println("A file name is required.");
                return null;
            }
            file = currentFile;
        } else {
            file = readPath(input);
            if (file == null) {
                return currentFile;
            }
        }

        try {
            system.saveSpreadsheet(spreadsheet, file);
            System.out.println("Spreadsheet saved to " + file);
            return file;
        } catch (SpreadsheetFileException e) {
            System.out.println(e.getMessage());
            return currentFile;
        }
    }

    private static Path readPath(String input) {
        if (input.isEmpty()) {
            System.out.println("A file name is required.");
            return null;
        }
        try {
            return Path.of(input);
        } catch (InvalidPathException e) {
            System.out.println("Invalid path: " + input);
            return null;
        }
    }

    private static void getCellValue(Spreadsheet spreadsheet) {
        CellCoordinate coordinate = readCoordinate();
        String content = spreadsheet.getCellValueAsString(coordinate);
        if (content.isEmpty()) {
            System.out.println("Cell " + coordinate.label() + " is empty");
        } else {
            System.out.println("Cell " + coordinate.label() + ": " + content);
        }
    }

    private static void setCellValue(Spreadsheet spreadsheet) {
        CellCoordinate coordinate = readCoordinate();
        String current = spreadsheet.getCellContent(coordinate)
                .map(CellContent::getContentText)
                .orElse("");

        if (current.isEmpty()) {
            System.out.print("Value for " + coordinate.label() + ": ");
        } else {
            System.out.print("Value for " + coordinate.label() + " [" + current + "] (Enter to keep, /clear to empty): ");
        }

        String input = readLine();
        if (input.isEmpty() && !current.isEmpty()) {
            System.out.println("Cell " + coordinate.label() + " unchanged");
            return;
        }

        if (input.equals("/clear")) {
            spreadsheet.clearCell(coordinate);
        } else {
            spreadsheet.setCellContent(coordinate, input);
        }
        System.out.println("Cell " + coordinate.label() + " updated");
    }

    private static void printSpreadsheet(Spreadsheet spreadsheet) {
        if (spreadsheet.isEmpty()) {
            System.out.println("Spreadsheet is empty");
            return;
        }

        int maxRow = spreadsheet.getBounds().maxRow();
        int maxColumn = spreadsheet.getBounds().maxColumn();

        // Column width = widest of the header and any value in that column.
        String[][] contents = new String[maxRow + 1][maxColumn + 1];
        int[] widths = new int[maxColumn + 1];
        for (int column = 1; column <= maxColumn; column++) {
            widths[column] = CellCoordinate.columnLabel(column).length();
            for (int row = 1; row <= maxRow; row++) {
                contents[row][column] = cellDisplayText(spreadsheet, new CellCoordinate(CellCoordinate.columnLabel(column), row));
                widths[column] = Math.max(widths[column], contents[row][column].length());
            }
        }

        int rowHeaderWidth = Integer.toString(maxRow).length();

        // Header
        System.out.printf("%" + rowHeaderWidth + "s |", "");
        for (int column = 1; column <= maxColumn; column++) {
            System.out.printf(" %-" + widths[column] + "s |", CellCoordinate.columnLabel(column));
        }
        System.out.println();

        // Rows
        for (int row = 1; row <= maxRow; row++) {
            System.out.printf("%" + rowHeaderWidth + "d |", row);
            for (int column = 1; column <= maxColumn; column++) {
                System.out.printf(" %-" + widths[column] + "s |", contents[row][column]);
            }
            System.out.println();
        }
    }

    private static String cellDisplayText(Spreadsheet spreadsheet, CellCoordinate coordinate) {
        try {
            return spreadsheet.getCellValueAsString(coordinate);
        } catch (CellValueException e) {
            return ERROR_PLACEHOLDER;
        }
    }

    private static CellCoordinate readCoordinate() {
        while (true) {
            System.out.print("Cell (e.g. A1): ");
            Matcher matcher = COORDINATE_PATTERN.matcher(readLine().toUpperCase());
            if (!matcher.matches()) {
                System.out.println("Invalid cell. Use a column of letters followed by a row, e.g. A1.");
                continue;
            }
            try {
                return new CellCoordinate(matcher.group(1), Integer.parseInt(matcher.group(2)));
            } catch (NumberFormatException e) {
                System.out.println("Invalid cell: row number is too large.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid cell: " + e.getMessage());
            }
        }
    }

    private static int readOption(int min, int max) {
        while (true) {
            System.out.print("Choose an option (" + min + "-" + max + "): ");
            String input = readLine();
            try {
                int option = Integer.parseInt(input);
                if (option >= min && option <= max) {
                    return option;
                }
            } catch (NumberFormatException ignored) {
                // Fall through to the error message below.
            }
            System.out.println("Invalid option. Enter a number between " + min + " and " + max + ".");
        }
    }

    private static String readLine() {
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }
}
