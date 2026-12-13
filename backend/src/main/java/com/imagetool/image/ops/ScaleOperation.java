package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/** Resizes with bilinear interpolation. */
public class ScaleOperation extends AbstractOperation {

    public static final ParamSpec FACTOR = new ParamSpec("factor", "Scale factor", 0.05, 4, 0.05, 0.5);
    static final int MAX_DIMENSION = 8000;

    public ScaleOperation() {
        super("scale", "Resize the image proportionally", Category.GEOMETRY, List.of(FACTOR));
    }

    @Override
    public boolean preservesDimensions() {
        return false;
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        double f = params.get(FACTOR);
        int sw = source.getWidth(), sh = source.getHeight();
        int w = Math.max(1, (int) Math.round(sw * f));
        int h = Math.max(1, (int) Math.round(sh * f));
        if (w > MAX_DIMENSION || h > MAX_DIMENSION) {
            throw new IllegalArgumentException("Scaled image would exceed " + MAX_DIMENSION + "px");
        }
        int[] in = ImageUtils.pixels(source);
        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            double fy = Math.max(0, (y + 0.5) * sh / h - 0.5);
            int y0 = (int) fy, y1 = Math.min(sh - 1, y0 + 1);
            double dy = fy - y0;
            for (int x = 0; x < w; x++) {
                double fx = Math.max(0, (x + 0.5) * sw / w - 0.5);
                int x0 = (int) fx, x1 = Math.min(sw - 1, x0 + 1);
                double dx = fx - x0;
                int p00 = in[y0 * sw + x0], p10 = in[y0 * sw + x1];
                int p01 = in[y1 * sw + x0], p11 = in[y1 * sw + x1];
                out[y * w + x] = ImageUtils.argb(
                        lerp2(ImageUtils.a(p00), ImageUtils.a(p10), ImageUtils.a(p01), ImageUtils.a(p11), dx, dy),
                        lerp2(ImageUtils.r(p00), ImageUtils.r(p10), ImageUtils.r(p01), ImageUtils.r(p11), dx, dy),
                        lerp2(ImageUtils.g(p00), ImageUtils.g(p10), ImageUtils.g(p01), ImageUtils.g(p11), dx, dy),
                        lerp2(ImageUtils.b(p00), ImageUtils.b(p10), ImageUtils.b(p01), ImageUtils.b(p11), dx, dy));
            }
        }
        return ImageUtils.fromPixels(out, w, h);
    }

    private static int lerp2(int c00, int c10, int c01, int c11, double dx, double dy) {
        double top = c00 + (c10 - c00) * dx;
        double bottom = c01 + (c11 - c01) * dx;
        return ImageUtils.clamp(top + (bottom - top) * dy);
    }
}
