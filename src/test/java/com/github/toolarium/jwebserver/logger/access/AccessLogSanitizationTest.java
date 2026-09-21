/*
 * AccessLogSanitizationTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.logger.access;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.toolarium.jwebserver.AbstractJWebServerTest;
import com.github.toolarium.jwebserver.JWebServer;
import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import com.github.toolarium.jwebserver.logger.VerboseLevel;
import io.restassured.RestAssured;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;


/**
 * Integration test verifying that AccessLogHttpHandler.sanitizeAuthorizationHeader()
 * redacts the Authorization header in the access log.
 *
 * @author patrick
 */
public class AccessLogSanitizationTest extends AbstractJWebServerTest {

    /**
     * Test that the Authorization header value is replaced with "***" in the access log
     * when ACCESS_CONSOLE verbose level is active and the log format includes the header.
     *
     * @throws InterruptedException if the wait for log flush is interrupted
     */
    @Test void testAuthorizationHeaderIsRedactedInAccessLog() throws InterruptedException {
        WebServerConfiguration config = newConfiguration();
        // log the Authorization request header so we can inspect it
        config.setVerboseLevel(VerboseLevel.ACCESS_CONSOLE);
        config.setAccessLogFormatString("%{i,Authorization}");

        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(capture));

        JWebServer server = null;
        try {
            server = run(config);
            RestAssured.port = config.getPort();
            // send a request carrying a real Authorization header
            given().header("Authorization", "Basic dXNlcjpwYXNz")
                   .when().get("/VERSION").then().statusCode(200);
            // give the IO thread time to flush the access log entry
            Thread.sleep(300);
        } finally {
            System.setOut(originalOut);
            if (server != null) {
                server.stop();
            }
        }

        String log = capture.toString();
        assertTrue(log.contains("***"), "Access log should contain redacted marker '***'");
        assertFalse(log.contains("dXNlcjpwYXNz"), "Access log must not contain the raw credential");
    }


    /**
     * Test that a request without an Authorization header produces a log entry without "***".
     *
     * @throws InterruptedException if the wait for log flush is interrupted
     */
    @Test void testRequestWithoutAuthorizationHeaderLogsEmpty() throws InterruptedException {
        WebServerConfiguration config = newConfiguration();
        config.setVerboseLevel(VerboseLevel.ACCESS_CONSOLE);
        config.setAccessLogFormatString("%{i,Authorization}");

        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(capture));

        JWebServer server = null;
        try {
            server = run(config);
            RestAssured.port = config.getPort();
            given().when().get("/VERSION").then().statusCode(200);
            Thread.sleep(300);
        } finally {
            System.setOut(originalOut);
            if (server != null) {
                server.stop();
            }
        }

        // no Authorization header → no redaction marker
        assertFalse(capture.toString().contains("***"),
                "Without an Authorization header the log entry should not contain '***'");
    }
}
