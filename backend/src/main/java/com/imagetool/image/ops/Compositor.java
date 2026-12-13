package com.imagetool.image.ops;

import java.awt.image.BufferedImage;

/** Combines an original and a processed image for masking and split preview. */
public final class Compositor {

    private Compositor() {}

    /** Where the mask is dark (luma < 128) the processed pixel is used; elsewhere the original is kept. */
    public static BufferedImage mask(BufferedImage original, BufferedImage processed, BufferedImage mask) {
        requireSameSize(original, processed, "processed image");
        requireSameSize(original, mask, "mask");
        int[] o = ImageUtils.pixels(original), p = ImageUtils.pixels(processed), m = ImageUtils.pixels(mask);
        int[] out = new int[o.length];
        for (int i = 0; i < o.length; i++) out[i] = ImageUtils.luma(m[i]) < 128 ? p[i] : o[i];
        return ImageUtils.fromPixels(out, original.getWidth(), original.getHeight());
    }

    /** Left splitPercent% of the width shows the processed image, the rest the original. */
    public static BufferedImage split(BufferedImage original, BufferedImage processed, double splitPercent) {
        requireSameSize(original, processed, "processed image");
        if (splitPercent < 0 || splitPercent > 100) throw new IllegalArgumentException("Split must be 0-100");
        int w = original.getWidth(), h = original.getHeight();
        int cut = (int) Math.round(w * splitPercent / 100.0);
        int[] o = ImageUtils.pixels(original), p = ImageUtils.pixels(processed);
        int[] out = new int[o.length];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) out[y * w + x] = x < cut ? p[y * w + x] : o[y * w + x];
        }
        return ImageUtils.fromPixels(out, w, h);
    }

    private static void requireSameSize(BufferedImage a, BufferedImage b, String what) {
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
            throw new IllegalArgumentException("The " + what + " must be " + a.getWidth() + "x" + a.getHeight()
                    + " but is " + b.getWidth() + "x" + b.getHeight());
        }
    }
}
