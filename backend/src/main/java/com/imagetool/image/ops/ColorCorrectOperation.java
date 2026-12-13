package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Removes colour casts by aligning the meaningful histogram peak of each channel to their average.
 * Values below 11 and above 244 are ignored when finding peaks, so blown highlights don't dominate.
 */
public class ColorCorrectOperation extends AbstractOperation {

    public ColorCorrectOperation() {
        super("color-correct", "Neutralise colour casts by aligning channel peaks", Category.COLOR, List.of());
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int[][] hist = HistogramSupport.compute(source);
        int pr = HistogramSupport.peak(hist[0], 11, 244);
        int pg = HistogramSupport.peak(hist[1], 11, 244);
        int pb = HistogramSupport.peak(hist[2], 11, 244);
        double avg = (pr + pg + pb) / 3.0;
        double dr = avg - pr, dg = avg - pg, db = avg - pb;
        int[] px = ImageUtils.pixels(source);
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            px[i] = ImageUtils.argb(ImageUtils.a(p),
                    ImageUtils.clamp(ImageUtils.r(p) + dr),
                    ImageUtils.clamp(ImageUtils.g(p) + dg),
                    ImageUtils.clamp(ImageUtils.b(p) + db));
        }
        return ImageUtils.fromPixels(px, source.getWidth(), source.getHeight());
    }
}
