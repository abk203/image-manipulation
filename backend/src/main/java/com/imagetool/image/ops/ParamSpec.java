package com.imagetool.image.ops;

/** Describes one numeric parameter an operation accepts, so the UI can render a control for it. */
public record ParamSpec(String name, String label, double min, double max, double step, double defaultValue) {

    public ParamSpec {
        if (min > max) throw new IllegalArgumentException("min > max for " + name);
        if (defaultValue < min || defaultValue > max) {
            throw new IllegalArgumentException("default out of range for " + name);
        }
    }

    public double clamp(double v) {
        return Math.max(min, Math.min(max, v));
    }
}
