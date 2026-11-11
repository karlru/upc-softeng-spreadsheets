package org.upc;

import org.upc.model.CellCoordinate;
import org.upc.model.Spreadsheet;

import java.util.Optional;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    private static final String NOT_IMPLEMENTED = "Not implemented yet";
    private static final Pattern COORDINATE_PATTERN = Pattern.compile("([A-Z]+)([0-9]+)");

    private static final Scanner scanner = new Scanner(System.in);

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
                createSpreadsheet();
                return true;
            case 2:
                System.out.println(NOT_IMPLEMENTED);
                return true;
            default:
                return false;
        }
    }

    private static void createSpreadsheet() {
        Spreadsheet spreadsheet = new Spreadsheet();
        boolean editing = true;
        while (editing) {
            System.out.println();
            System.out.println("=== New spreadsheet ===");
            System.out.println("1. Get cell value");
            System.out.println("2. Set cell value");
            System.out.println("3. Show whole spreadsheet");
            System.out.println("4. Save spreadsheet");
            System.out.println("5. Return to start");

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
                    System.out.println(NOT_IMPLEMENTED);
                    break;
                default:
                    editing = false;
                    break;
            }
        }
    }

    private static void getCellValue(Spreadsheet spreadsheet) {
        CellCoordinate coordinate = readCoordinate();
        Optional<String> content = spreadsheet.getCellContent(coordinate);
        if (content.isEmpty()) {
            System.out.println("Cell " + coordinate.column() + coordinate.row() + " is empty");
        } else {
            System.out.println("Cell " + coordinate.column() + coordinate.row() + ": " + content.get());
        }
    }

    private static void setCellValue(Spreadsheet spreadsheet) {
        CellCoordinate coordinate = readCoordinate();
        System.out.print("Value for " + coordinate.column() + coordinate.row() + ": ");
        spreadsheet.setCellContent(coordinate, readLine());
        System.out.println("Cell " + coordinate.column() + coordinate.row() + " updated");
    }

    private static void printSpreadsheet(Spreadsheet spreadsheet) {
        if (spreadsheet.isEmpty()) {
            System.out.println("Spreadsheet is empty");
            return;
        }

        int maxRow = spreadsheet.getMaxRow();
        int maxColumn = spreadsheet.getMaxColumn();

        // Column width = widest of the header and any value in that column.
        String[][] contents = new String[maxRow + 1][maxColumn + 1];
        int[] widths = new int[maxColumn + 1];
        for (int column = 1; column <= maxColumn; column++) {
            widths[column] = CellCoordinate.columnLabel(column).length();
            for (int row = 1; row <= maxRow; row++) {
                contents[row][column] = spreadsheet
                        .getCellContent(new CellCoordinate(CellCoordinate.columnLabel(column), row))
                        .orElse("");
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
