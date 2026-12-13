package com.imagetool.image.ops;

import java.util.List;

/** Applies a 3x3 colour transform to each pixel's RGB vector. Alpha is preserved. */
public class ColorMatrixOperation extends PixelOperation {

    public ColorMatrixOperation(String name, String description, double[][] m) {
        super(name, description, Category.COLOR, List.of(), (argb, p) -> {
            int r = ImageUtils.r(argb), g = ImageUtils.g(argb), b = ImageUtils.b(argb);
            return ImageUtils.argb(ImageUtils.a(argb),
                    ImageUtils.clamp(m[0][0] * r + m[0][1] * g + m[0][2] * b),
                    ImageUtils.clamp(m[1][0] * r + m[1][1] * g + m[1][2] * b),
                    ImageUtils.clamp(m[2][0] * r + m[2][1] * g + m[2][2] * b));
        });
        if (m.length != 3 || m[0].length != 3 || m[1].length != 3 || m[2].length != 3) {
            throw new IllegalArgumentException("Colour matrix must be 3x3");
        }
    }
}
