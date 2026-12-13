package com.imagetool.image.ops;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Properties every registered operation must satisfy. Runs once per operation per property. */
class OperationContractTest {

    static Stream<ImageOperation> operations() {
        return Operations.all().stream();
    }

    @ParameterizedTest(name = "{0} does not mutate its input")
    @MethodSource("operations")
    void doesNotMutateInput(ImageOperation op) {
        BufferedImage img = TestImages.noise(17, 11, 7);
        int[] before = ImageUtils.pixels(img);
        op.apply(img, OperationParams.empty());
        assertArrayEquals(before, ImageUtils.pixels(img));
    }

    @ParameterizedTest(name = "{0} returns a new image")
    @MethodSource("operations")
    void returnsNewInstance(ImageOperation op) {
        BufferedImage img = TestImages.noise(9, 9, 3);
        BufferedImage out = op.apply(img, OperationParams.empty());
        assertNotNull(out);
        assertNotSame(img, out);
    }

    @ParameterizedTest(name = "{0} honours preservesDimensions")
    @MethodSource("operations")
    void dimensionsMatchDeclaration(ImageOperation op) {
        BufferedImage img = TestImages.noise(20, 13, 5);
        BufferedImage out = op.apply(img, OperationParams.empty());
        boolean same = out.getWidth() == 20 && out.getHeight() == 13;
        assertEquals(op.preservesDimensions(), same);
    }

    @ParameterizedTest(name = "{0} handles a 1x1 image")
    @MethodSource("operations")
    void handlesSinglePixel(ImageOperation op) {
        BufferedImage out = op.apply(TestImages.solid(1, 1, TestImages.rgb(10, 200, 90)), OperationParams.empty());
        assertTrue(out.getWidth() >= 1 && out.getHeight() >= 1);
    }

    @ParameterizedTest(name = "{0} is deterministic")
    @MethodSource("operations")
    void isDeterministic(ImageOperation op) {
        BufferedImage img = TestImages.noise(12, 8, 11);
        assertArrayEquals(ImageUtils.pixels(op.apply(img, OperationParams.empty())),
                ImageUtils.pixels(op.apply(img, OperationParams.empty())));
    }

    @ParameterizedTest(name = "{0} accepts every parameter at its minimum")
    @MethodSource("operations")
    void acceptsMinimumParams(ImageOperation op) {
        Map<String, Double> p = new HashMap<>();
        op.params().forEach(s -> p.put(s.name(), s.min()));
        if (op instanceof LevelsAdjustOperation) {
            p.put("black", 0.0); p.put("mid", 1.0); p.put("white", 2.0);
        }
        assertNotNull(op.apply(TestImages.noise(8, 8, 1), OperationParams.of(p)));
    }

    @ParameterizedTest(name = "{0} accepts every parameter at its maximum")
    @MethodSource("operations")
    void acceptsMaximumParams(ImageOperation op) {
        Map<String, Double> p = new HashMap<>();
        op.params().forEach(s -> p.put(s.name(), s.max()));
        if (op instanceof LevelsAdjustOperation) {
            p.put("black", 253.0); p.put("mid", 254.0); p.put("white", 255.0);
        }
        assertNotNull(op.apply(TestImages.noise(8, 8, 2), OperationParams.of(p)));
    }

    @ParameterizedTest(name = "{0} keeps transparency when it preserves size")
    @MethodSource("operations")
    void preservesAlpha(ImageOperation op) {
        if (!op.preservesDimensions()) return;
        BufferedImage img = TestImages.solid(6, 6, 0x40808080);
        BufferedImage out = op.apply(img, OperationParams.empty());
        assertEquals(0x40, ImageUtils.a(out.getRGB(3, 3)));
    }

    @ParameterizedTest(name = "{0} has a usable description")
    @MethodSource("operations")
    void hasMetadata(ImageOperation op) {
        assertTrue(op.name().matches("[a-z-]+"), op.name());
        assertFalse(op.description().isBlank());
        assertNotNull(op.category());
    }
}
