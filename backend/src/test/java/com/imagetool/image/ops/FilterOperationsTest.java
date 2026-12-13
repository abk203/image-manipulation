package com.imagetool.image.ops;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.image.BufferedImage;
import java.util.Map;

import static com.imagetool.image.ops.TestImages.rgb;
import static org.junit.jupiter.api.Assertions.*;

class FilterOperationsTest {

    private final OperationRegistry registry = new OperationRegistry(Operations.all());

    private BufferedImage run(String op, BufferedImage img) {
        return registry.find(op).orElseThrow().apply(img, OperationParams.empty());
    }

    @ParameterizedTest(name = "{0} leaves the interior of a flat image unchanged")
    @ValueSource(strings = {"blur", "sharpen", "emboss"})
    void flatInteriorUnchanged(String op) {
        int c = rgb(90, 120, 150);
        BufferedImage out = run(op, TestImages.solid(9, 9, c));
        assertEquals(c, out.getRGB(4, 4));
    }

    @Test
    void blurSpreadsASinglePoint() {
        BufferedImage img = TestImages.solid(5, 5, rgb(0, 0, 0));
        img.setRGB(2, 2, rgb(160, 160, 160));
        BufferedImage out = run("blur", img);
        assertEquals(40, ImageUtils.r(out.getRGB(2, 2)));
        assertEquals(20, ImageUtils.r(out.getRGB(1, 2)));
        assertEquals(10, ImageUtils.r(out.getRGB(1, 1)));
        assertEquals(0, ImageUtils.r(out.getRGB(0, 0)));
    }

    @Test
    void moreBlurPassesSmoothMore() {
        BufferedImage img = TestImages.noise(20, 20, 3);
        ImageOperation blur = registry.find("blur").orElseThrow();
        double one = variance(blur.apply(img, OperationParams.of(Map.of("passes", 1.0))));
        double five = variance(blur.apply(img, OperationParams.of(Map.of("passes", 5.0))));
        assertTrue(five < one);
    }

    @Test
    void sharpenIncreasesContrastAtAnEdge() {
        BufferedImage img = TestImages.solid(10, 10, rgb(100, 100, 100));
        for (int y = 0; y < 10; y++) for (int x = 5; x < 10; x++) img.setRGB(x, y, rgb(150, 150, 150));
        BufferedImage out = run("sharpen", img);
        assertTrue(ImageUtils.r(out.getRGB(4, 5)) < 100);
        assertTrue(ImageUtils.r(out.getRGB(5, 5)) > 150);
    }

    @Test
    void edgeDetectIsBlackOnFlatImage() {
        BufferedImage out = run("edge-detect", TestImages.solid(6, 6, rgb(200, 30, 30)));
        for (int p : ImageUtils.pixels(out)) assertEquals(0, ImageUtils.r(p));
    }

    @Test
    void edgeDetectFindsAVerticalEdge() {
        BufferedImage img = TestImages.solid(10, 10, rgb(0, 0, 0));
        for (int y = 0; y < 10; y++) for (int x = 5; x < 10; x++) img.setRGB(x, y, rgb(255, 255, 255));
        BufferedImage out = run("edge-detect", img);
        assertEquals(255, ImageUtils.r(out.getRGB(5, 5)));
        assertEquals(0, ImageUtils.r(out.getRGB(1, 5)));
        assertEquals(0, ImageUtils.r(out.getRGB(8, 5)));
    }

    @Test
    void convolutionRejectsEvenKernel() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConvolutionOperation("x", "x", new double[][] {{1, 1}, {1, 1}}));
    }

    @Test
    void convolutionRejectsNonSquareKernel() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConvolutionOperation("x", "x", new double[][] {{1, 1, 1}, {1, 1}, {1, 1, 1}}));
    }

    private static double variance(BufferedImage img) {
        int[] px = ImageUtils.pixels(img);
        double mean = 0;
        for (int p : px) mean += ImageUtils.r(p);
        mean /= px.length;
        double v = 0;
        for (int p : px) v += Math.pow(ImageUtils.r(p) - mean, 2);
        return v / px.length;
    }
}
