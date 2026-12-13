package com.imagetool.image.ops;

import java.awt.image.BufferedImage;

/** Small pixel helpers shared by operations. All images are normalised to TYPE_INT_ARGB. */
public final class ImageUtils {

    private ImageUtils() {}

    public static BufferedImage toArgb(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_ARGB) return src;
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        var g = out.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    public static BufferedImage blank(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }

    public static BufferedImage copy(BufferedImage src) {
        BufferedImage out = blank(src.getWidth(), src.getHeight());
        out.setRGB(0, 0, src.getWidth(), src.getHeight(), pixels(src), 0, src.getWidth());
        return out;
    }

    public static int[] pixels(BufferedImage img) {
        return img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth());
    }

    public static BufferedImage fromPixels(int[] px, int w, int h) {
        BufferedImage out = blank(w, h);
        out.setRGB(0, 0, w, h, px, 0, w);
        return out;
    }

    public static int a(int argb) { return (argb >>> 24) & 0xFF; }
    public static int r(int argb) { return (argb >> 16) & 0xFF; }
    public static int g(int argb) { return (argb >> 8) & 0xFF; }
    public static int b(int argb) { return argb & 0xFF; }

    public static int clamp(double v) {
        return v < 0 ? 0 : v > 255 ? 255 : (int) Math.round(v);
    }

    public static int argb(int a, int r, int g, int b) {
        return (a << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    public static double luma(int argb) {
        return 0.2126 * r(argb) + 0.7152 * g(argb) + 0.0722 * b(argb);
    }
}
