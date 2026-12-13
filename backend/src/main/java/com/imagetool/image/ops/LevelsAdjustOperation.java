package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Levels adjustment: maps black point b -> 0, mid point m -> 128 and white point w -> 255 with a
 * quadratic curve fitted through those three points. Requires b < m < w.
 */
public class LevelsAdjustOperation extends AbstractOperation {

    public static final ParamSpec BLACK = new ParamSpec("black", "Black point", 0, 253, 1, 20);
    public static final ParamSpec MID = new ParamSpec("mid", "Mid point", 1, 254, 1, 128);
    public static final ParamSpec WHITE = new ParamSpec("white", "White point", 2, 255, 1, 235);

    public LevelsAdjustOperation() {
        super("levels-adjust", "Set black, mid and white points", Category.TONE, List.of(BLACK, MID, WHITE));
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        double b = params.get(BLACK), m = params.get(MID), w = params.get(WHITE);
        if (!(b < m && m < w)) {
            throw new IllegalArgumentException("Levels require black < mid < white");
        }
        int[] lut = lookupTable(b, m, w);
        int[] px = ImageUtils.pixels(source);
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            px[i] = ImageUtils.argb(ImageUtils.a(p), lut[ImageUtils.r(p)], lut[ImageUtils.g(p)], lut[ImageUtils.b(p)]);
        }
        return ImageUtils.fromPixels(px, source.getWidth(), source.getHeight());
    }

    /** Precomputes the curve for all 256 input values. */
    static int[] lookupTable(double b, double m, double w) {
        double A = b * b * (m - w) - b * (m * m - w * w) + w * m * m - m * w * w;
        double Aa = -b * (128 - 255) + 128 * w - 255 * m;
        double Ab = b * b * (128 - 255) + 255 * m * m - 128 * w * w;
        double Ac = b * b * (255 * m - 128 * w) - b * (255 * m * m - 128 * w * w);
        double ca = Aa / A, cb = Ab / A, cc = Ac / A;
        int[] lut = new int[256];
        for (int x = 0; x < 256; x++) lut[x] = ImageUtils.clamp(ca * x * x + cb * x + cc);
        return lut;
    }
}
