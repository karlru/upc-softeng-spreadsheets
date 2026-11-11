package org.upc.model.content;

public class CellContentFactory {
    public CellContent create(String contentText) {
        String trimmed = contentText.trim();
        if (trimmed.startsWith("=")) {
            throw new UnsupportedOperationException("Formula contents are not implemented yet");
        }
        if (NumericContent.isNumericText(trimmed)) {
            return new NumericContent(Double.parseDouble(trimmed));
        }
        return new TextContent(contentText);
    }
}
