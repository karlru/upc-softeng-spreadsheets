package org.upc.model;

public class Cell {
    private String content;

    public Cell(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    protected void setContent(String content) {
        this.content = content;
    }
}
