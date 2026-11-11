package org.upc.model;

import java.util.regex.Pattern;

public record CellCoordinate(String column, int row) implements Comparable<CellCoordinate> {
    // We allow columns of up to 6 characters as otherwise their index doesn't fit the integer range
    private static final Pattern COLUMN_PATTERN = Pattern.compile("[A-Z]{1,6}");

    public CellCoordinate {
        if (column == null || !COLUMN_PATTERN.matcher(column).matches()) {
            throw new IllegalArgumentException("Invalid cell coordinate: column name doesn't match correct pattern");
        }
        if (row <= 0) {
            throw new IllegalArgumentException("Invalid cell coordinate: row number must be >=1");
        }
    }

    public int columnIndex() {
        // Get the sequence number of the column based on its letters
        int index = 0;
        for (int i = 0; i < column.length(); i++) {
            index = index * 26 + (column.charAt(i) - 'A' + 1);
        }
        return index;
    }

    public String label() {
        return column + row;
    }

    public static String columnLabel(int columnIndex) {
        // Helper function to convert the numerical sequence into the column label (A, B, AB, ...)
        StringBuilder name = new StringBuilder();
        while (columnIndex > 0) {
            columnIndex--;
            name.insert(0, (char) ('A' + columnIndex % 26));
            columnIndex /= 26;
        }
        return name.toString();
    }

    @Override
    public int compareTo(CellCoordinate other) {
        // Compare first by column, then by row
        int byColumn = Integer.compare(columnIndex(), other.columnIndex());
        if (byColumn != 0) {
            return byColumn;
        }
        return Integer.compare(row, other.row);
    }

    @Override
    public String toString() {
        return label();
    }
}
