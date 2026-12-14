package com.automation.tests.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.model.ScreenCapture;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Render the Extent model offline without loading Spark, FreeMarker or third-party scripts. */
public final class ExtentHtml {
    private ExtentHtml() {}

    private static final String HEADER =
            """
            <!doctype html><html lang="en"><head><meta charset="UTF-8">
            <meta http-equiv="Content-Security-Policy" content="default-src 'none'; img-src data:; style-src 'unsafe-inline'; base-uri 'none'; form-action 'none'">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Extent Reports</title>
            <style>
            *{box-sizing:border-box}body{margin:0;background:#f2f5f9;color:#1a2e46;font:16px/1.5 system-ui,sans-serif}
            main{max-width:1024px;margin:auto;padding:28px 20px}header{border-top:5px solid #0b8778;background:#122840;
            border-radius:10px;padding:20px 24px;color:white;margin-bottom:20px}h1{font-size:26px;margin:0 0 6px}
            p{margin:0;color:#d4e4fa}details{background:white;border:1px solid #d4deeb;border-radius:8px;margin:9px 0}
            summary{padding:13px 16px;cursor:pointer;font-weight:600;overflow-wrap:anywhere}
            b{font-size:12px;display:inline-block;min-width:56px;text-align:center;margin:0 12px 0 4px;
            padding:2px 6px;letter-spacing:.04em;border-radius:5px;background:#fff2c4;color:#734e06}
            .PASS{background:#ddf6ea;color:#095843}.FAIL{background:#ffe3e3;color:#96222a}
            ul{margin:0;padding:0 18px 10px;list-style:none}li{padding:9px 0;border-top:1px solid #e2e7ee;
            white-space:pre-wrap;overflow-wrap:anywhere}img{display:block;max-width:96%;margin:0 auto 12px}
            </style></head><body><main><header><h1>Extent Reports</h1>
            """;

    /** Encode every dynamic text field, including exception messages and Gherkin input. */
    private static String escape(String text) {
        return String.valueOf(text)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String badge(Status status) {
        return "<b class=\"" + status.name() + "\">" + status.name() + "</b>";
    }

    public static void write(ExtentReports report, Path path) {
        var tests = report.getReport().getTestList();
        long passed = tests.stream().filter(t -> t.getStatus() == Status.PASS).count();
        long failed = tests.stream().filter(t -> t.getStatus() == Status.FAIL).count();
        var html =
                new StringBuilder(HEADER)
                        .append("<p>")
                        .append(tests.size())
                        .append(" attempts · ")
                        .append(passed)
                        .append(" passed · ")
                        .append(failed)
                        .append(" failed · ")
                        .append(tests.size() - passed - failed)
                        .append(" other</p></header>");
        for (var test : tests) {
            html.append(test.getStatus() == Status.FAIL ? "<details open>" : "<details>")
                    .append("<summary>")
                    .append(badge(test.getStatus()))
                    .append(escape(test.getName()))
                    .append("</summary><ul>");
            for (var log : test.getLogs()) {
                html.append("<li>")
                        .append(badge(log.getStatus()))
                        .append(escape(log.getDetails()))
                        .append("</li>");
            }
            html.append("</ul>");
            for (var media : test.getMedia()) {
                if (media instanceof ScreenCapture image && image.getBase64() != null) {
                    String data = image.getBase64();
                    if (!data.startsWith(ScreenCapture.BASE64_ENCODED))
                        data = ScreenCapture.BASE64_ENCODED + data;
                    html.append("<img alt=\"Failure screenshot\" src=\"")
                            .append(escape(data))
                            .append("\">");
                }
            }
            html.append("</details>");
        }
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            Files.writeString(path, html.append("</main></body></html>").toString());
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot write " + path, error);
        }
    }
}
