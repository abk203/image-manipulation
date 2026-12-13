package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/** Mirrors the image horizontally or vertically. */
public class FlipOperation extends AbstractOperation {

    public enum Axis { HORIZONTAL, VERTICAL }

    private final Axis axis;

    public FlipOperation(Axis axis) {
        super(axis == Axis.HORIZONTAL ? "flip-horizontal" : "flip-vertical",
              axis == Axis.HORIZONTAL ? "Mirror left to right" : "Mirror top to bottom",
              Category.GEOMETRY, List.of());
        this.axis = axis;
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int w = source.getWidth(), h = source.getHeight();
        int[] in = ImageUtils.pixels(source);
        int[] out = new int[in.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int sx = axis == Axis.HORIZONTAL ? w - 1 - x : x;
                int sy = axis == Axis.VERTICAL ? h - 1 - y : y;
                out[y * w + x] = in[sy * w + sx];
            }
        }
        return ImageUtils.fromPixels(out, w, h);
    }
}
