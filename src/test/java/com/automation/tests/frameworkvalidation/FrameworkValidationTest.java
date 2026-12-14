package com.automation.tests.frameworkvalidation;

import com.automation.utils.errors.AutomationException;
import com.automation.utils.ui.VisualHelper;
import com.automation.utils.Retry;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.atomic.AtomicInteger;

import javax.imageio.ImageIO;

/** Deterministic tests for framework primitives, independent of public demo sites. */
public class FrameworkValidationTest {
    @Test
    public void retryRecovers() {
        AtomicInteger count = new AtomicInteger();
        Assert.assertEquals(
                Retry.run(
                        "test",
                        3,
                        0,
                        e -> true,
                        () -> {
                            if (count.incrementAndGet() < 3)
                                throw new IllegalStateException("temporary");
                            return "ok";
                        }),
                "ok");
        Assert.assertEquals(count.get(), 3);
    }

    @Test
    public void retryExhaustion() {
        AtomicInteger count = new AtomicInteger();
        try {
            Retry.run(
                    "test",
                    2,
                    0,
                    e -> true,
                    () -> {
                        count.incrementAndGet();
                        throw new IllegalStateException("temporary");
                    });
            Assert.fail("Expected exception");
        } catch (AutomationException e) {
            Assert.assertTrue(e.getCause() instanceof IllegalStateException);
            Assert.assertEquals(count.get(), 2);
        }
    }

    @Test
    public void permanentFailureIsNotRetried() {
        AtomicInteger count = new AtomicInteger();
        try {
            Retry.run(
                    "test",
                    3,
                    0,
                    e -> false,
                    () -> {
                        count.incrementAndGet();
                        throw new IllegalArgumentException("permanent");
                    });
            Assert.fail("Expected exception");
        } catch (AutomationException e) {
            Assert.assertEquals(count.get(), 1);
        }
    }

    private byte[] png(int color) throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, color);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    @Test
    public void visualComparison() throws Exception {
        Assert.assertEquals(VisualHelper.difference(png(0), png(0)), 0.0);
        Assert.assertEquals(VisualHelper.difference(png(0), png(0xffffff)), 0.25);
    }
}
