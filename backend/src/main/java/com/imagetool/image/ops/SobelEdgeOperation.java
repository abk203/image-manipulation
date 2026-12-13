package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/** Edge detection using the Sobel gradient magnitude of the image's luma. */
public class SobelEdgeOperation extends AbstractOperation {

    private static final int[][] GX = {{-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}};
    private static final int[][] GY = {{-1, -2, -1}, {0, 0, 0}, {1, 2, 1}};

    public SobelEdgeOperation() {
        super("edge-detect", "Highlight edges using the Sobel operator", Category.FILTER, List.of());
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int w = source.getWidth(), h = source.getHeight();
        int[] in = ImageUtils.pixels(source);
        double[] luma = new double[in.length];
        for (int i = 0; i < in.length; i++) luma[i] = ImageUtils.luma(in[i]);
        int[] out = new int[in.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double gx = 0, gy = 0;
                for (int ky = -1; ky <= 1; ky++) {
                    int sy = Math.min(h - 1, Math.max(0, y + ky));
                    for (int kx = -1; kx <= 1; kx++) {
                        int sx = Math.min(w - 1, Math.max(0, x + kx));
                        double l = luma[sy * w + sx];
                        gx += GX[ky + 1][kx + 1] * l;
                        gy += GY[ky + 1][kx + 1] * l;
                    }
                }
                int v = ImageUtils.clamp(Math.sqrt(gx * gx + gy * gy));
                out[y * w + x] = ImageUtils.argb(ImageUtils.a(in[y * w + x]), v, v, v);
            }
        }
        return ImageUtils.fromPixels(out, w, h);
    }
}
