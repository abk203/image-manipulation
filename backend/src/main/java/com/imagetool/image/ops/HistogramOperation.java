package com.imagetool.image.ops;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

/** Renders a 256x256 line graph of the red, green and blue histograms. */
public class HistogramOperation extends AbstractOperation {

    public static final int SIZE = 256;

    public HistogramOperation() {
        super("histogram", "Plot the red, green and blue histograms", Category.ANALYSIS, List.of());
    }

    @Override
    public boolean preservesDimensions() {
        return false;
    }

    @Override
    public BufferedImage apply(BufferedImage source, OperationParams params) {
        int[][] hist = HistogramSupport.compute(source);
        int max = 1;
        for (int[] ch : hist) for (int c : ch) max = Math.max(max, c);

        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        var g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, SIZE, SIZE);
        g.setColor(new Color(225, 225, 225));
        for (int i = 32; i < SIZE; i += 32) {
            g.drawLine(i, 0, i, SIZE);
            g.drawLine(0, i, SIZE, i);
        }
        Color[] colors = {new Color(220, 40, 40), new Color(30, 160, 60), new Color(40, 80, 220)};
        g.setStroke(new BasicStroke(1.2f));
        for (int c = 0; c < 3; c++) {
            g.setColor(colors[c]);
            for (int v = 1; v < 256; v++) {
                int y0 = SIZE - 1 - (int) Math.round((SIZE - 1) * hist[c][v - 1] / (double) max);
                int y1 = SIZE - 1 - (int) Math.round((SIZE - 1) * hist[c][v] / (double) max);
                g.drawLine(v - 1, y0, v, y1);
            }
        }
        g.dispose();
        return out;
    }
}
