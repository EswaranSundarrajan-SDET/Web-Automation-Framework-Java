package com.automation.utils.ui;

import java.awt.image.BufferedImage;
import java.io.*;

import javax.imageio.ImageIO;

/** Compares screenshots against explicitly approved, browser-specific baselines. */
public final class VisualHelper {
    private VisualHelper() {}

    public static double difference(byte[] expected, byte[] actual) throws IOException {
        BufferedImage a = ImageIO.read(new ByteArrayInputStream(expected)),
                b = ImageIO.read(new ByteArrayInputStream(actual));
        if (a == null || b == null) throw new IOException("Invalid screenshot");
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) return 1;
        long changed = 0;
        for (int y = 0; y < a.getHeight(); y++)
            for (int x = 0; x < a.getWidth(); x++) if (a.getRGB(x, y) != b.getRGB(x, y)) changed++;
        return changed / (double) ((long) a.getWidth() * a.getHeight());
    }
}
