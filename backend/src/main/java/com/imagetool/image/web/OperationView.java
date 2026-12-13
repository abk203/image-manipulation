package com.imagetool.image.web;

import com.imagetool.image.ops.ImageOperation;
import com.imagetool.image.ops.ParamSpec;

import java.util.List;

public record OperationView(String name, String description, String category,
                            boolean preservesDimensions, List<ParamSpec> params) {

    public static OperationView of(ImageOperation op) {
        return new OperationView(op.name(), op.description(), op.category().name().toLowerCase(),
                op.preservesDimensions(), op.params());
    }
}
