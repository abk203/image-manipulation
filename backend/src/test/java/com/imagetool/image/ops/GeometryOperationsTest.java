package com.imagetool.image.ops;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.image.BufferedImage;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeometryOperationsTest {

    private final OperationRegistry registry = new OperationRegistry(Operations.all());

    private BufferedImage run(String op, BufferedImage img, Map<String, Double> p) {
        return registry.find(op).orElseThrow().apply(img, OperationParams.of(p));
    }

    @Test
    void flipHorizontalMovesLeftToRight() {
        BufferedImage out = run("flip-horizontal", TestImages.coordinates(5, 3), Map.of());
        assertEquals(4, ImageUtils.r(out.getRGB(0, 1)));
        assertEquals(1, ImageUtils.g(out.getRGB(0, 1)));
    }

    @Test
    void flipVerticalMovesTopToBottom() {
        BufferedImage out = run("flip-vertical", TestImages.coordinates(5, 3), Map.of());
        assertEquals(2, ImageUtils.g(out.getRGB(0, 0)));
        assertEquals(0, ImageUtils.r(out.getRGB(0, 0)));
    }

    @Test
    void doubleFlipIsIdentity() {
        BufferedImage img = TestImages.noise(7, 4, 2);
        BufferedImage out = run("flip-horizontal", run("flip-horizontal", img, Map.of()), Map.of());
        assertArrayEquals(ImageUtils.pixels(img), ImageUtils.pixels(out));
    }

    @Test
    void rotateQuarterSwapsDimensionsAndMovesCorner() {
        BufferedImage out = run("rotate", TestImages.coordinates(4, 2), Map.of("quarterTurns", 1.0));
        assertEquals(2, out.getWidth());
        assertEquals(4, out.getHeight());
        // the bottom-left pixel (0, 1) becomes the top-left after a clockwise turn
        assertEquals(0, ImageUtils.r(out.getRGB(0, 0)));
        assertEquals(1, ImageUtils.g(out.getRGB(0, 0)));
    }

    @Test
    void rotateHalfEqualsBothFlips() {
        BufferedImage img = TestImages.noise(6, 5, 12);
        BufferedImage rotated = run("rotate", img, Map.of("quarterTurns", 2.0));
        BufferedImage flipped = run("flip-vertical", run("flip-horizontal", img, Map.of()), Map.of());
        assertArrayEquals(ImageUtils.pixels(flipped), ImageUtils.pixels(rotated));
    }

    @ParameterizedTest(name = "scale {0}x{1} by {2} -> {3}x{4}")
    @CsvSource({"100, 50, 0.5, 50, 25", "10, 10, 2, 20, 20", "3, 3, 0.05, 1, 1", "7, 5, 1.5, 11, 8"})
    void scaleDimensions(int w, int h, double f, int ew, int eh) {
        BufferedImage out = run("scale", TestImages.noise(w, h, 1), Map.of("factor", f));
        assertEquals(ew, out.getWidth());
        assertEquals(eh, out.getHeight());
    }

    @Test
    void scaleKeepsFlatColour() {
        int c = TestImages.rgb(12, 34, 56);
        BufferedImage out = run("scale", TestImages.solid(8, 8, c), Map.of("factor", 2.5));
        for (int p : ImageUtils.pixels(out)) assertEquals(c, p);
    }

    @ParameterizedTest(name = "crop {0},{1} {2}x{3}% of 100x50")
    @CsvSource({"0, 0, 100, 100, 100, 50, 0, 0", "10, 20, 50, 50, 50, 25, 10, 10", "90, 90, 100, 100, 10, 5, 90, 45"})
    void cropRegion(double l, double t, double w, double h, int ew, int eh, int ex, int ey) {
        BufferedImage out = run("crop", TestImages.coordinates(100, 50),
                Map.of("left", l, "top", t, "width", w, "height", h));
        assertEquals(ew, out.getWidth());
        assertEquals(eh, out.getHeight());
        assertEquals(ex, ImageUtils.r(out.getRGB(0, 0)));
        assertEquals(ey, ImageUtils.g(out.getRGB(0, 0)));
    }

    @Test
    void histogramIsAFixedSizeChart() {
        BufferedImage out = run("histogram", TestImages.noise(30, 30, 5), Map.of());
        assertEquals(HistogramOperation.SIZE, out.getWidth());
        assertEquals(HistogramOperation.SIZE, out.getHeight());
    }
}
