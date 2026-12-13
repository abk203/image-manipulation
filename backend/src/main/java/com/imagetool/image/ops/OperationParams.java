package com.imagetool.image.ops;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Immutable bag of numeric parameters supplied by the caller. Missing values fall back to defaults. */
public final class OperationParams {

    private static final OperationParams EMPTY = new OperationParams(Map.of());
    private final Map<String, Double> values;

    private OperationParams(Map<String, Double> values) {
        this.values = Collections.unmodifiableMap(new HashMap<>(values));
    }

    public static OperationParams of(Map<String, Double> values) {
        return values == null || values.isEmpty() ? EMPTY : new OperationParams(values);
    }

    public static OperationParams empty() {
        return EMPTY;
    }

    /** Returns the caller's value clamped to the spec's range, or the spec's default when absent. */
    public double get(ParamSpec spec) {
        Double v = values.get(spec.name());
        if (v == null || v.isNaN()) return spec.defaultValue();
        return spec.clamp(v);
    }

    public int getInt(ParamSpec spec) {
        return (int) Math.round(get(spec));
    }
}
