package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

/**
 * Lossy compression using a 2D Haar wavelet transform. The image is padded to a power-of-two square,
 * transformed per channel, the smallest "percentage" of distinct coefficient magnitudes is zeroed,
 * and the result is inverse-transformed and cropped back.
 */
public class HaarCompressionOperation extends AbstractOperation {

    public static final ParamSpec PERCENTAGE = new ParamSpec("percentage", "Compression %", 0, 100, 1, 50);
    private static final double SQRT2 = Math.sqrt(2);

    public HaarCompressionOperation() {
        super("compress", "Wavelet compression (higher % = smaller, blockier)", Category.TONE, List.of(PERCENTAGE));
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        double pct = params.get(PERCENTAGE);
        int w = source.getWidth(), h = source.getHeight();
        int n = 1;
        while (n < Math.max(w, h)) n <<= 1;
        int[] in = ImageUtils.pixels(source);

        double[][][] ch = new double[3][n][n];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int p = in[y * w + x];
                ch[0][y][x] = ImageUtils.r(p);
                ch[1][y][x] = ImageUtils.g(p);
                ch[2][y][x] = ImageUtils.b(p);
            }
        }
        for (double[][] c : ch) forward(c, n);
        double threshold = threshold(ch, pct);
        if (threshold >= 0) {
            for (double[][] c : ch) {
                for (double[] row : c) {
                    for (int i = 0; i < n; i++) if (Math.abs(row[i]) <= threshold) row[i] = 0;
                }
            }
        }
        for (double[][] c : ch) inverse(c, n);

        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out[y * w + x] = ImageUtils.argb(ImageUtils.a(in[y * w + x]),
                        ImageUtils.clamp(ch[0][y][x]), ImageUtils.clamp(ch[1][y][x]), ImageUtils.clamp(ch[2][y][x]));
            }
        }
        return ImageUtils.fromPixels(out, w, h);
    }

    /** Returns the magnitude at or below which coefficients are dropped, or -1 for no compression. */
    static double threshold(double[][][] channels, double pct) {
        double[] mags = Arrays.stream(channels).flatMap(Arrays::stream).flatMapToDouble(Arrays::stream)
                .map(Math::abs).filter(v -> v > 1e-9).distinct().sorted().toArray();
        int k = (int) Math.floor(mags.length * pct / 100.0);
        if (k <= 0) return -1;
        return mags[Math.min(k, mags.length) - 1];
    }

    static void forward(double[][] m, int n) {
        double[] tmp = new double[n];
        for (int c = n; c > 1; c /= 2) {
            for (int y = 0; y < n; y++) step(m[y], c, tmp);
            double[] col = new double[n];
            for (int x = 0; x < n; x++) {
                for (int y = 0; y < c; y++) col[y] = m[y][x];
                step(col, c, tmp);
                for (int y = 0; y < c; y++) m[y][x] = col[y];
            }
        }
    }

    static void inverse(double[][] m, int n) {
        double[] tmp = new double[n];
        for (int c = 2; c <= n; c *= 2) {
            double[] col = new double[n];
            for (int x = 0; x < n; x++) {
                for (int y = 0; y < c; y++) col[y] = m[y][x];
                unstep(col, c, tmp);
                for (int y = 0; y < c; y++) m[y][x] = col[y];
            }
            for (int y = 0; y < n; y++) unstep(m[y], c, tmp);
        }
    }

    private static void step(double[] a, int len, double[] tmp) {
        int half = len / 2;
        for (int i = 0; i < half; i++) {
            tmp[i] = (a[2 * i] + a[2 * i + 1]) / SQRT2;
            tmp[half + i] = (a[2 * i] - a[2 * i + 1]) / SQRT2;
        }
        System.arraycopy(tmp, 0, a, 0, len);
    }

    private static void unstep(double[] a, int len, double[] tmp) {
        int half = len / 2;
        for (int i = 0; i < half; i++) {
            double avg = a[i], diff = a[half + i];
            tmp[2 * i] = (avg + diff) / SQRT2;
            tmp[2 * i + 1] = (avg - diff) / SQRT2;
        }
        System.arraycopy(tmp, 0, a, 0, len);
    }
}
