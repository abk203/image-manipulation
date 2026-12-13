package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Convolves the image with an odd-sized square kernel. Pixels outside the image are treated as
 * absent (their weight is skipped), so edges do not darken. "passes" repeats the filter.
 */
public class ConvolutionOperation extends AbstractOperation {

    public static final ParamSpec PASSES = new ParamSpec("passes", "Strength", 1, 10, 1, 1);

    private final double[][] kernel;

    public ConvolutionOperation(String name, String description, double[][] kernel) {
        super(name, description, Category.FILTER, List.of(PASSES));
        if (kernel.length % 2 == 0) throw new IllegalArgumentException("Kernel size must be odd");
        for (double[] row : kernel) {
            if (row.length != kernel.length) throw new IllegalArgumentException("Kernel must be square");
        }
        this.kernel = kernel;
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int passes = params.getInt(PASSES);
        BufferedImage current = source;
        for (int i = 0; i < passes; i++) {
            current = convolve(current, kernel);
        }
        return current == source ? ImageUtils.copy(source) : current;
    }

    static BufferedImage convolve(BufferedImage src, double[][] k) {
        int w = src.getWidth(), h = src.getHeight(), half = k.length / 2;
        int[] in = ImageUtils.pixels(src);
        int[] out = new int[in.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double r = 0, g = 0, b = 0;
                for (int ky = -half; ky <= half; ky++) {
                    int sy = y + ky;
                    if (sy < 0 || sy >= h) continue;
                    for (int kx = -half; kx <= half; kx++) {
                        int sx = x + kx;
                        if (sx < 0 || sx >= w) continue;
                        double weight = k[ky + half][kx + half];
                        int p = in[sy * w + sx];
                        r += weight * ImageUtils.r(p);
                        g += weight * ImageUtils.g(p);
                        b += weight * ImageUtils.b(p);
                    }
                }
                int self = in[y * w + x];
                out[y * w + x] = ImageUtils.argb(ImageUtils.a(self), ImageUtils.clamp(r), ImageUtils.clamp(g), ImageUtils.clamp(b));
            }
        }
        return ImageUtils.fromPixels(out, w, h);
    }
}
