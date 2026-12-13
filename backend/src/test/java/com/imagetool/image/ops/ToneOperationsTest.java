package com.imagetool.image.ops;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.imagetool.image.ops.TestImages.rgb;
import static org.junit.jupiter.api.Assertions.*;

class ToneOperationsTest {

    private final OperationRegistry registry = new OperationRegistry(Operations.all());

    private BufferedImage run(String op, BufferedImage img, Map<String, Double> params) {
        return registry.find(op).orElseThrow().apply(img, OperationParams.of(params));
    }

    @ParameterizedTest(name = "brightness {0} on 100 -> {1}")
    @CsvSource({"40, 140", "-40, 60", "200, 255", "-200, 0", "0, 100"})
    void brightness(double amount, int expected) {
        int p = run("brightness", TestImages.solid(1, 1, rgb(100, 100, 100)), Map.of("amount", amount)).getRGB(0, 0);
        assertEquals(expected, ImageUtils.r(p));
    }

    @ParameterizedTest(name = "contrast {0} on 200 -> {1}")
    @CsvSource({"1, 200", "2, 255", "0, 128", "0.5, 164"})
    void contrast(double factor, int expected) {
        int p = run("contrast", TestImages.solid(1, 1, rgb(200, 200, 200)), Map.of("factor", factor)).getRGB(0, 0);
        assertEquals(expected, ImageUtils.r(p));
    }

    @ParameterizedTest(name = "threshold 128 on grey {0} -> {1}")
    @CsvSource({"0, 0", "127, 0", "128, 255", "255, 255"})
    void threshold(int grey, int expected) {
        int p = run("threshold", TestImages.solid(1, 1, rgb(grey, grey, grey)), Map.of("level", 128.0)).getRGB(0, 0);
        assertEquals(expected, ImageUtils.r(p));
    }

    @ParameterizedTest(name = "posterize to {0} levels")
    @ValueSource(ints = {2, 3, 4, 8, 16})
    void posterizeLimitsDistinctValues(int levels) {
        BufferedImage out = run("posterize", TestImages.noise(40, 40, 9), Map.of("levels", (double) levels));
        Set<Integer> reds = new HashSet<>();
        for (int p : ImageUtils.pixels(out)) reds.add(ImageUtils.r(p));
        assertTrue(reds.size() <= levels, "got " + reds.size());
    }

    @Test
    void levelsMapsControlPoints() {
        int[] lut = LevelsAdjustOperation.lookupTable(20, 100, 200);
        assertEquals(0, lut[20]);
        assertEquals(128, lut[100]);
        assertEquals(255, lut[200]);
    }

    @Test
    void levelsIdentityCurve() {
        int[] lut = LevelsAdjustOperation.lookupTable(0, 128, 255);
        for (int x = 0; x < 256; x++) assertTrue(Math.abs(lut[x] - x) <= 1, "x=" + x);
    }

    @Test
    void levelsRejectsUnorderedPoints() {
        assertThrows(IllegalArgumentException.class, () -> run("levels-adjust", TestImages.noise(4, 4, 1),
                Map.of("black", 150.0, "mid", 100.0, "white", 200.0)));
    }

    @Test
    void ditherOutputsOnlyBlackAndWhite() {
        BufferedImage out = run("dither", TestImages.noise(30, 30, 4), Map.of());
        for (int p : ImageUtils.pixels(out)) {
            int v = ImageUtils.r(p);
            assertTrue(v == 0 || v == 255);
            assertEquals(v, ImageUtils.g(p));
        }
    }

    @Test
    void ditherOfMidGreyIsRoughlyHalfWhite() {
        BufferedImage out = run("dither", TestImages.solid(40, 40, rgb(128, 128, 128)), Map.of());
        long white = java.util.Arrays.stream(ImageUtils.pixels(out)).filter(p -> ImageUtils.r(p) == 255).count();
        assertTrue(white > 700 && white < 900, "white=" + white);
    }

    @Test
    void compressZeroPercentIsLossless() {
        BufferedImage img = TestImages.noise(13, 7, 8);
        BufferedImage out = run("compress", img, Map.of("percentage", 0.0));
        assertArrayEquals(ImageUtils.pixels(img), ImageUtils.pixels(out));
    }

    @Test
    void compressHundredPercentFlattensToBlack() {
        BufferedImage out = run("compress", TestImages.noise(8, 8, 8), Map.of("percentage", 100.0));
        for (int p : ImageUtils.pixels(out)) assertEquals(0, ImageUtils.r(p));
    }

    @ParameterizedTest(name = "compression error grows with {0}%")
    @ValueSource(doubles = {10, 50, 90})
    void compressionErrorIsBounded(double pct) {
        BufferedImage img = TestImages.coordinates(32, 32);
        BufferedImage out = run("compress", img, Map.of("percentage", pct));
        double err = 0;
        int[] a = ImageUtils.pixels(img), b = ImageUtils.pixels(out);
        for (int i = 0; i < a.length; i++) err += Math.abs(ImageUtils.r(a[i]) - ImageUtils.r(b[i]));
        assertTrue(err / a.length < 32, "mean error " + err / a.length);
    }

    @Test
    void haarRoundTripIsExact() {
        double[][] m = {{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}, {13, 14, 15, 16}};
        double[][] copy = new double[4][];
        for (int i = 0; i < 4; i++) copy[i] = m[i].clone();
        HaarCompressionOperation.forward(m, 4);
        HaarCompressionOperation.inverse(m, 4);
        for (int y = 0; y < 4; y++) for (int x = 0; x < 4; x++) assertEquals(copy[y][x], m[y][x], 1e-9);
    }
}
