package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/** Rotates clockwise by a multiple of 90 degrees (lossless). */
public class RotateOperation extends AbstractOperation {

    public static final ParamSpec QUARTER_TURNS = new ParamSpec("quarterTurns", "Quarter turns clockwise", 1, 3, 1, 1);

    public RotateOperation() {
        super("rotate", "Rotate clockwise in 90° steps", Category.GEOMETRY, List.of(QUARTER_TURNS));
    }

    @Override
    public boolean preservesDimensions() {
        return false;
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int turns = params.getInt(QUARTER_TURNS);
        BufferedImage current = source;
        for (int i = 0; i < turns; i++) current = rotateOnce(current);
        return current;
    }

    private static BufferedImage rotateOnce(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        int[] in = ImageUtils.pixels(src);
        int[] out = new int[in.length];
        // output is h wide, w tall; out(x, y) = in(y, h - 1 - x)
        for (int y = 0; y < w; y++) {
            for (int x = 0; x < h; x++) {
                out[y * h + x] = in[(h - 1 - x) * w + y];
            }
        }
        return ImageUtils.fromPixels(out, h, w);
    }
}
