package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.List;

/** Crops to a rectangle expressed as percentages of the image size, so it works at any resolution. */
public class CropOperation extends AbstractOperation {

    public static final ParamSpec LEFT = new ParamSpec("left", "Left %", 0, 99, 1, 10);
    public static final ParamSpec TOP = new ParamSpec("top", "Top %", 0, 99, 1, 10);
    public static final ParamSpec WIDTH = new ParamSpec("width", "Width %", 1, 100, 1, 80);
    public static final ParamSpec HEIGHT = new ParamSpec("height", "Height %", 1, 100, 1, 80);

    public CropOperation() {
        super("crop", "Keep a rectangular region", Category.GEOMETRY, List.of(LEFT, TOP, WIDTH, HEIGHT));
    }

    @Override
    public boolean preservesDimensions() {
        return false;
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int sw = source.getWidth(), sh = source.getHeight();
        int x = (int) Math.floor(sw * params.get(LEFT) / 100.0);
        int y = (int) Math.floor(sh * params.get(TOP) / 100.0);
        x = Math.min(x, sw - 1);
        y = Math.min(y, sh - 1);
        int w = Math.max(1, Math.min(sw - x, (int) Math.round(sw * params.get(WIDTH) / 100.0)));
        int h = Math.max(1, Math.min(sh - y, (int) Math.round(sh * params.get(HEIGHT) / 100.0)));
        int[] px = source.getRGB(x, y, w, h, null, 0, w);
        return ImageUtils.fromPixels(px, w, h);
    }
}
