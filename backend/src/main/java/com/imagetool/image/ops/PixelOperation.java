package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/** An operation where every output pixel depends only on the same input pixel. */
public class PixelOperation extends AbstractOperation {

    @FunctionalInterface
    public interface PixelFunction {
        int map(int argb, OperationParams params);
    }

    private final PixelFunction fn;

    public PixelOperation(String name, String description, Category category,
                          List<ParamSpec> params, PixelFunction fn) {
        super(name, description, category, params);
        this.fn = fn;
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int w = source.getWidth(), h = source.getHeight();
        int[] px = ImageUtils.pixels(source);
        for (int i = 0; i < px.length; i++) {
            px[i] = fn.map(px[i], params);
        }
        return ImageUtils.fromPixels(px, w, h);
    }
}
