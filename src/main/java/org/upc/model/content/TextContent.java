package org.upc.model.content;

import org.upc.exceptions.NonNumericOperandException;
import org.upc.model.CellValueResolver;

public final class TextContent extends CellContent {
    public TextContent(String text) {
        super(text);
    }

    @Override
    public double getValueAsDouble(CellValueResolver resolver) {
        String text = getContentText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        if (!NumericContent.isNumericText(text)) {
            throw new NonNumericOperandException("Cannot get a number from text \"" + getContentText() + "\"");
        }
        return Double.parseDouble(text);
    }
}
