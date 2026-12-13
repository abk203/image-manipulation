package com.imagetool.image.ops;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

import static com.imagetool.image.ops.TestImages.rgb;
import static org.junit.jupiter.api.Assertions.*;

class SupportClassesTest {

    private static final ParamSpec SPEC = new ParamSpec("x", "X", 0, 10, 1, 5);

    @Test
    void paramsUseDefaultWhenMissing() {
        assertEquals(5, OperationParams.empty().get(SPEC));
    }

    @Test
    void paramsClampHighValues() {
        assertEquals(10, OperationParams.of(Map.of("x", 99.0)).get(SPEC));
    }

    @Test
    void paramsClampLowValues() {
        assertEquals(0, OperationParams.of(Map.of("x", -3.0)).get(SPEC));
    }

    @Test
    void paramsIgnoreNaN() {
        assertEquals(5, OperationParams.of(Map.of("x", Double.NaN)).get(SPEC));
    }

    @Test
    void paramsRoundForIntegers() {
        assertEquals(4, OperationParams.of(Map.of("x", 3.6)).getInt(SPEC));
    }

    @Test
    void specRejectsInvertedRange() {
        assertThrows(IllegalArgumentException.class, () -> new ParamSpec("x", "X", 5, 1, 1, 3));
    }

    @Test
    void specRejectsDefaultOutsideRange() {
        assertThrows(IllegalArgumentException.class, () -> new ParamSpec("x", "X", 0, 1, 1, 3));
    }

    @Test
    void registryFindsByName() {
        OperationRegistry r = new OperationRegistry(Operations.all());
        assertTrue(r.find("blur").isPresent());
        assertTrue(r.find("nope").isEmpty());
    }

    @Test
    void registryHasAtLeastTwentyTwoOperations() {
        assertTrue(new OperationRegistry(Operations.all()).all().size() >= 22);
    }

    @Test
    void registryRejectsDuplicates() {
        ImageOperation a = new FlipOperation(FlipOperation.Axis.HORIZONTAL);
        assertThrows(IllegalArgumentException.class, () -> new OperationRegistry(List.of(a, a)));
    }

    @Test
    void clampBounds() {
        assertEquals(0, ImageUtils.clamp(-5));
        assertEquals(255, ImageUtils.clamp(300));
        assertEquals(128, ImageUtils.clamp(127.6));
    }

    @Test
    void toArgbConvertsOtherTypes() {
        BufferedImage rgbImg = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        assertEquals(BufferedImage.TYPE_INT_ARGB, ImageUtils.toArgb(rgbImg).getType());
    }

    @Test
    void maskAppliesOnlyWhereDark() {
        BufferedImage original = TestImages.solid(2, 1, rgb(10, 10, 10));
        BufferedImage processed = TestImages.solid(2, 1, rgb(200, 200, 200));
        BufferedImage mask = TestImages.solid(2, 1, rgb(255, 255, 255));
        mask.setRGB(0, 0, rgb(0, 0, 0));
        BufferedImage out = Compositor.mask(original, processed, mask);
        assertEquals(rgb(200, 200, 200), out.getRGB(0, 0));
        assertEquals(rgb(10, 10, 10), out.getRGB(1, 0));
    }

    @Test
    void maskRejectsWrongSize() {
        BufferedImage a = TestImages.solid(2, 2, 0);
        assertThrows(IllegalArgumentException.class,
                () -> Compositor.mask(a, a, TestImages.solid(3, 2, 0)));
    }

    @Test
    void splitDividesAtPercentage() {
        BufferedImage original = TestImages.solid(10, 1, rgb(0, 0, 0));
        BufferedImage processed = TestImages.solid(10, 1, rgb(255, 255, 255));
        BufferedImage out = Compositor.split(original, processed, 30);
        assertEquals(rgb(255, 255, 255), out.getRGB(2, 0));
        assertEquals(rgb(0, 0, 0), out.getRGB(3, 0));
    }

    @Test
    void splitRejectsOutOfRange() {
        BufferedImage a = TestImages.solid(2, 2, 0);
        assertThrows(IllegalArgumentException.class, () -> Compositor.split(a, a, 120));
    }

    @Test
    void histogramPeakWithinRange() {
        int[] channel = new int[256];
        channel[5] = 100;
        channel[50] = 10;
        assertEquals(50, HistogramSupport.peak(channel, 11, 244));
    }
}
