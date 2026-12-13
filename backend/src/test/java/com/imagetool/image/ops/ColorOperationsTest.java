package com.imagetool.image.ops;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.awt.image.BufferedImage;

import static com.imagetool.image.ops.TestImages.rgb;
import static org.junit.jupiter.api.Assertions.*;

class ColorOperationsTest {

    private final OperationRegistry registry = new OperationRegistry(Operations.all());

    private int applyToPixel(String op, int argb) {
        return registry.find(op).orElseThrow().apply(TestImages.solid(1, 1, argb), OperationParams.empty()).getRGB(0, 0);
    }

    @ParameterizedTest(name = "{0} of ({1},{2},{3}) = {4}")
    @CsvSource({
            "red-component, 200, 50, 10, 200",
            "green-component, 200, 50, 10, 50",
            "blue-component, 200, 50, 10, 10",
            "value-component, 200, 50, 10, 200",
            "intensity-component, 200, 50, 10, 87",
            "luma-component, 200, 50, 10, 79",
            "red-component, 0, 255, 255, 0",
            "value-component, 0, 0, 0, 0",
            "intensity-component, 255, 255, 255, 255",
            "luma-component, 255, 255, 255, 255"
    })
    void greyscaleComponents(String op, int r, int g, int b, int expected) {
        int out = applyToPixel(op, rgb(r, g, b));
        assertEquals(expected, ImageUtils.r(out));
        assertEquals(expected, ImageUtils.g(out));
        assertEquals(expected, ImageUtils.b(out));
    }

    @Test
    void invertIsItsOwnInverse() {
        BufferedImage img = TestImages.noise(10, 10, 42);
        ImageOperation invert = registry.find("invert").orElseThrow();
        BufferedImage twice = invert.apply(invert.apply(img, OperationParams.empty()), OperationParams.empty());
        assertArrayEquals(ImageUtils.pixels(img), ImageUtils.pixels(twice));
    }

    @Test
    void invertBlackIsWhite() {
        assertEquals(rgb(255, 255, 255), applyToPixel("invert", rgb(0, 0, 0)));
    }

    @Test
    void sepiaOfWhiteIsClampedWarmWhite() {
        int out = applyToPixel("sepia", rgb(255, 255, 255));
        assertEquals(255, ImageUtils.r(out));
        assertEquals(255, ImageUtils.g(out));
        assertEquals(239, ImageUtils.b(out));
    }

    @Test
    void sepiaMakesRedAtLeastBlue() {
        int out = applyToPixel("sepia", rgb(90, 120, 200));
        assertTrue(ImageUtils.r(out) >= ImageUtils.b(out));
    }

    @Test
    void colorCorrectAlignsChannelPeaks() {
        BufferedImage img = TestImages.solid(8, 8, rgb(100, 130, 160));
        BufferedImage out = registry.find("color-correct").orElseThrow().apply(img, OperationParams.empty());
        int p = out.getRGB(0, 0);
        assertEquals(130, ImageUtils.r(p));
        assertEquals(130, ImageUtils.g(p));
        assertEquals(130, ImageUtils.b(p));
    }

    @Test
    void colorCorrectLeavesNeutralImageAlone() {
        BufferedImage img = TestImages.solid(4, 4, rgb(120, 120, 120));
        BufferedImage out = registry.find("color-correct").orElseThrow().apply(img, OperationParams.empty());
        assertArrayEquals(ImageUtils.pixels(img), ImageUtils.pixels(out));
    }

    @Test
    void colorMatrixRejectsWrongShape() {
        assertThrows(IllegalArgumentException.class,
                () -> new ColorMatrixOperation("bad", "bad", new double[][] {{1, 0}, {0, 1}}));
    }
}
