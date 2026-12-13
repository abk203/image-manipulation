package com.imagetool.image.service;

import com.imagetool.image.ops.ImageUtils;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Decodes uploads (PNG, JPEG, BMP, GIF) and encodes everything as lossless PNG. */
@Component
public class ImageCodec {

    public static final String CONTENT_TYPE = "image/png";

    public BufferedImage decode(byte[] bytes) {
        try {
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) throw new IllegalArgumentException("That file isn't a supported image (PNG, JPEG, BMP or GIF)");
            return ImageUtils.toArgb(img);
        } catch (IOException e) {
            throw new IllegalArgumentException("The image could not be read: " + e.getMessage());
        }
    }

    public byte[] encode(BufferedImage img) {
        try (var out = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
