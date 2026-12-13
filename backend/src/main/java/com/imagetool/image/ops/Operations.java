package com.imagetool.image.ops;

import com.imagetool.image.ops.ImageOperation.Category;

import java.util.List;

import static com.imagetool.image.ops.ImageUtils.*;

/** Factory for the built-in operation set. */
public final class Operations {

    public static final ParamSpec BRIGHTNESS = new ParamSpec("amount", "Amount", -255, 255, 1, 40);
    public static final ParamSpec CONTRAST = new ParamSpec("factor", "Contrast", 0, 3, 0.05, 1.3);
    public static final ParamSpec THRESHOLD = new ParamSpec("level", "Level", 0, 255, 1, 128);
    public static final ParamSpec POSTERIZE = new ParamSpec("levels", "Colours per channel", 2, 16, 1, 4);

    private Operations() {}

    public static List<ImageOperation> all() {
        return List.of(
                // Colour components
                channel("red-component", "Show only the red channel as greyscale", 0),
                channel("green-component", "Show only the green channel as greyscale", 1),
                channel("blue-component", "Show only the blue channel as greyscale", 2),
                new PixelOperation("value-component", "Greyscale using max(R, G, B)", Category.COLOR, List.of(),
                        (p, x) -> grey(p, Math.max(r(p), Math.max(g(p), b(p))))),
                new PixelOperation("intensity-component", "Greyscale using the average of R, G, B", Category.COLOR, List.of(),
                        (p, x) -> grey(p, (r(p) + g(p) + b(p)) / 3.0)),
                new ColorMatrixOperation("luma-component", "Perceptual greyscale (Rec. 709 luma)", new double[][] {
                        {0.2126, 0.7152, 0.0722}, {0.2126, 0.7152, 0.0722}, {0.2126, 0.7152, 0.0722}}),
                new ColorMatrixOperation("sepia", "Warm vintage tone", new double[][] {
                        {0.393, 0.769, 0.189}, {0.349, 0.686, 0.168}, {0.272, 0.534, 0.131}}),
                new PixelOperation("invert", "Photographic negative", Category.COLOR, List.of(),
                        (p, x) -> argb(a(p), 255 - r(p), 255 - g(p), 255 - b(p))),
                new ColorCorrectOperation(),

                // Tone
                new PixelOperation("brightness", "Brighten or darken", Category.TONE, List.of(BRIGHTNESS), (p, x) -> {
                    int d = x.getInt(BRIGHTNESS);
                    return argb(a(p), r(p) + d, g(p) + d, b(p) + d);
                }),
                new PixelOperation("contrast", "Increase or reduce contrast around mid-grey", Category.TONE, List.of(CONTRAST), (p, x) -> {
                    double f = x.get(CONTRAST);
                    return argb(a(p), clamp((r(p) - 128) * f + 128), clamp((g(p) - 128) * f + 128), clamp((b(p) - 128) * f + 128));
                }),
                new PixelOperation("threshold", "Pure black and white at a cut-off", Category.TONE, List.of(THRESHOLD), (p, x) -> {
                    int v = Math.round(luma(p)) >= x.get(THRESHOLD) ? 255 : 0;
                    return argb(a(p), v, v, v);
                }),
                new PixelOperation("posterize", "Reduce the number of colour levels", Category.TONE, List.of(POSTERIZE), (p, x) -> {
                    int n = x.getInt(POSTERIZE);
                    return argb(a(p), quantize(r(p), n), quantize(g(p), n), quantize(b(p), n));
                }),
                new LevelsAdjustOperation(),
                new DitherOperation(),
                new HaarCompressionOperation(),

                // Filters
                new ConvolutionOperation("blur", "Gaussian blur", new double[][] {
                        {1 / 16.0, 1 / 8.0, 1 / 16.0}, {1 / 8.0, 1 / 4.0, 1 / 8.0}, {1 / 16.0, 1 / 8.0, 1 / 16.0}}),
                new ConvolutionOperation("sharpen", "Sharpen detail", new double[][] {
                        {-1 / 8.0, -1 / 8.0, -1 / 8.0, -1 / 8.0, -1 / 8.0},
                        {-1 / 8.0, 1 / 4.0, 1 / 4.0, 1 / 4.0, -1 / 8.0},
                        {-1 / 8.0, 1 / 4.0, 1.0, 1 / 4.0, -1 / 8.0},
                        {-1 / 8.0, 1 / 4.0, 1 / 4.0, 1 / 4.0, -1 / 8.0},
                        {-1 / 8.0, -1 / 8.0, -1 / 8.0, -1 / 8.0, -1 / 8.0}}),
                new ConvolutionOperation("emboss", "Raised relief effect", new double[][] {
                        {-2, -1, 0}, {-1, 1, 1}, {0, 1, 2}}),
                new SobelEdgeOperation(),

                // Geometry
                new FlipOperation(FlipOperation.Axis.HORIZONTAL),
                new FlipOperation(FlipOperation.Axis.VERTICAL),
                new RotateOperation(),
                new ScaleOperation(),
                new CropOperation(),

                // Analysis
                new HistogramOperation());
    }

    private static ImageOperation channel(String name, String desc, int index) {
        return new PixelOperation(name, desc, Category.COLOR, List.of(),
                (p, x) -> grey(p, index == 0 ? r(p) : index == 1 ? g(p) : b(p)));
    }

    private static int grey(int p, double v) {
        int c = clamp(v);
        return argb(a(p), c, c, c);
    }

    static int quantize(int v, int levels) {
        double step = 255.0 / (levels - 1);
        return clamp(Math.round(v / step) * step);
    }
}
