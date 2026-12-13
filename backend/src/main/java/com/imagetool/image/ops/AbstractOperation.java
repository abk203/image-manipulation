package com.imagetool.image.ops;

import java.util.List;

/** Holds the descriptive fields every operation shares. */
public abstract class AbstractOperation implements ImageOperation {

    private final String name;
    private final String description;
    private final Category category;
    private final List<ParamSpec> params;

    protected AbstractOperation(String name, String description, Category category, List<ParamSpec> params) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.params = List.copyOf(params);
    }

    @Override public String name() { return name; }
    @Override public String description() { return description; }
    @Override public Category category() { return category; }
    @Override public List<ParamSpec> params() { return params; }
}
