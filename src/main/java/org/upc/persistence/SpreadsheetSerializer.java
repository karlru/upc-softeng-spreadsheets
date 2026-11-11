package org.upc.persistence;

import org.upc.model.Spreadsheet;

import java.nio.file.Path;

public interface SpreadsheetSerializer {
    void save(Spreadsheet spreadsheet, Path file);

    Spreadsheet load(Path file);
}
