package org.upc.model.content;

public class CellContentFactory {
    public CellContent create(String contentText) {
        String trimmed = contentText.trim();
        if (trimmed.startsWith("=")) {
            return new FormulaContent(contentText);
        }
        if (NumericContent.isNumericText(trimmed)) {
            return new NumericContent(Double.parseDouble(trimmed));
        }
        return new TextContent(contentText);
    }
}
