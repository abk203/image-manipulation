package com.imagetool.image.ops;

import java.awt.image.BufferedImage;

/** Computes per-channel histograms. index 0 = red, 1 = green, 2 = blue. */
public final class HistogramSupport {

    private HistogramSupport() {}

    public static int[][] compute(BufferedImage img) {
        int[][] hist = new int[3][256];
        for (int p : ImageUtils.pixels(img)) {
            hist[0][ImageUtils.r(p)]++;
            hist[1][ImageUtils.g(p)]++;
            hist[2][ImageUtils.b(p)]++;
        }
        return hist;
    }

    /** Value with the highest count within [lo, hi]. */
    public static int peak(int[] channel, int lo, int hi) {
        int best = lo;
        for (int v = lo; v <= hi; v++) if (channel[v] > channel[best]) best = v;
        return best;
    }
}
