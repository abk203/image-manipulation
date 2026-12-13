package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/**
 * A single image transformation. Implementations must not mutate the source image.
 * New operations are added by implementing this interface and registering them (open/closed principle).
 */
public interface ImageOperation {

    /** Stable machine name used by the API, e.g. "blur". */
    String name();

    /** Human readable description shown in the UI. */
    String description();

    /** Category used to group operations in the UI. */
    Category category();

    default List<ParamSpec> params() {
        return List.of();
    }

    /** Whether output has the same width and height as input. Masking and split preview require this. */
    default boolean preservesDimensions() {
        return true;
    }

    BufferedImage apply(BufferedImage source, OperationParams params);

    enum Category { COLOR, FILTER, GEOMETRY, TONE, ANALYSIS }
}
