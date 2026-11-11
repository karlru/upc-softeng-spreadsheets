package org.upc;

import org.upc.model.Spreadsheet;
import org.upc.persistence.S2VSpreadsheetSerializer;
import org.upc.persistence.SpreadsheetSerializer;

import java.nio.file.Path;

public class SpreadsheetSystem {
    private final SpreadsheetSerializer serializer;

    public SpreadsheetSystem() {
        this.serializer = new S2VSpreadsheetSerializer();
    }

    public void saveSpreadsheet(Spreadsheet spreadsheet, Path file) {
        serializer.save(spreadsheet, file);
    }

    public Spreadsheet loadSpreadsheet(Path file) {
        return serializer.load(file);
    }
}
