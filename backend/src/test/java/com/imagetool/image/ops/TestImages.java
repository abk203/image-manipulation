package com.imagetool.image.ops;

import java.awt.image.BufferedImage;
import java.util.Random;

/** Deterministic images for tests. */
final class TestImages {

    private TestImages() {}

    static BufferedImage solid(int w, int h, int argb) {
        BufferedImage img = ImageUtils.blank(w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) img.setRGB(x, y, argb);
        return img;
    }

    static BufferedImage noise(int w, int h, long seed) {
        Random r = new Random(seed);
        BufferedImage img = ImageUtils.blank(w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) img.setRGB(x, y, 0xFF000000 | r.nextInt(0x1000000));
        return img;
    }

    /** Each pixel encodes its own coordinates: red = x, green = y. Handy for geometry tests. */
    static BufferedImage coordinates(int w, int h) {
        BufferedImage img = ImageUtils.blank(w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) img.setRGB(x, y, ImageUtils.argb(255, x, y, 0));
        return img;
    }

    static int rgb(int r, int g, int b) {
        return ImageUtils.argb(255, r, g, b);
    }
}
