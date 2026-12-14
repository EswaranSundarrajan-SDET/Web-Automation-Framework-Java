package com.automation.tests.frameworkvalidation;

import com.automation.tests.reporting.ExtentHtml;
import com.aventstack.extentreports.ExtentReports;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.util.Base64;

/** Prove that arbitrary scenario text stays text, including on failed attempts. */
public class ExtentHtmlTest {
    @Test
    public void sparkIsAbsentFromTheTestRuntime() {
        var loader = ExtentReports.class.getClassLoader();
        Assert.assertNull(
                loader.getResource(
                        "com/aventstack/extentreports/offline/spark/js/spark-script.js"));
        Assert.assertNull(
                loader.getResource(
                        "com/aventstack/extentreports/reporter/ExtentSparkReporter.class"));
        Assert.assertNull(loader.getResource("freemarker/template/Configuration.class"));
    }

    @Test
    public void failuresAreEscapedAndScreenshotsRemainInline() throws Exception {
        var model = new ExtentReports();
        String png = Base64.getEncoder().encodeToString(new byte[] {1, 2, 3});
        model.createTest("<script>test</script>")
                .fail("<img onerror='test'> & failed")
                .addScreenCaptureFromBase64String(png);
        model.createTest("Passed scenario").pass("Ready");
        model.flush();
        var file = Files.createTempFile("extent-", ".html");
        try {
            ExtentHtml.write(model, file);
            String html = Files.readString(file);
            Assert.assertTrue(html.contains("2 attempts · 1 passed · 1 failed"));
            Assert.assertTrue(html.contains("&lt;script&gt;test&lt;/script&gt;"));
            Assert.assertTrue(html.contains("&lt;img onerror=&#39;test&#39;&gt; &amp; failed"));
            Assert.assertTrue(html.contains("src=\"data:image/png;base64," + png + "\""));
            Assert.assertTrue(html.contains("default-src 'none'"));
            Assert.assertFalse(html.contains("<script"));
            Assert.assertFalse(html.contains("spark-script"));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
