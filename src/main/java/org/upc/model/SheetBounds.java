package org.upc.model;

public record SheetBounds(int maxRow, int maxColumn) {
    public boolean isEmpty() {
        return maxRow == 0 && maxColumn == 0;
    }
}
