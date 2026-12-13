package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/** Floyd–Steinberg error-diffusion dithering to pure black and white. */
public class DitherOperation extends AbstractOperation {

    public DitherOperation() {
        super("dither", "Black-and-white dithering (Floyd–Steinberg)", Category.TONE, List.of());
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int w = source.getWidth(), h = source.getHeight();
        int[] in = ImageUtils.pixels(source);
        double[] lum = new double[in.length];
        for (int i = 0; i < in.length; i++) lum[i] = ImageUtils.luma(in[i]);
        int[] out = new int[in.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                double old = lum[i];
                int nv = old < 128 ? 0 : 255;
                double err = old - nv;
                out[i] = ImageUtils.argb(ImageUtils.a(in[i]), nv, nv, nv);
                if (x + 1 < w) lum[i + 1] += err * 7 / 16;
                if (y + 1 < h) {
                    if (x > 0) lum[i + w - 1] += err * 3 / 16;
                    lum[i + w] += err * 5 / 16;
                    if (x + 1 < w) lum[i + w + 1] += err * 1 / 16;
                }
            }
        }
        return ImageUtils.fromPixels(out, w, h);
    }
}
