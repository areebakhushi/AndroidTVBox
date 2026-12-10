package com.streamix.tv.models;

public class GenreFilter {
    private final String id;
    private final String label;

    public GenreFilter(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
}
