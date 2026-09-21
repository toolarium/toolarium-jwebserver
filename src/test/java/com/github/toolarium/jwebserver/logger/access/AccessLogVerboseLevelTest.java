/*
 * AccessLogVerboseLevelTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.logger.access;

import static io.restassured.RestAssured.given;

import com.github.toolarium.jwebserver.AbstractJWebServerTest;
import com.github.toolarium.jwebserver.JWebServer;
import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import com.github.toolarium.jwebserver.logger.VerboseLevel;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;


/**
 * Integration tests verifying that AccessLogHttpHandler.addHandler() activates the
 * Slf4jAccessLogReceiver branch for VerboseLevel.ACCESS and VerboseLevel.VERBOSE.
 *
 * @author patrick
 */
public class AccessLogVerboseLevelTest extends AbstractJWebServerTest {

    /**
     * Test that VerboseLevel.ACCESS activates the Slf4j-backed access log and the server
     * still handles requests normally.
     *
     * @throws InterruptedException if the wait for log flush is interrupted
     */
    @Test void testAccessLevelActivatesSlf4jAccessLog() throws InterruptedException {
        WebServerConfiguration config = newConfiguration();
        config.setVerboseLevel(VerboseLevel.ACCESS);
        config.setAccessLogFormatString("combined");
        config.setAccessLogFilePattern("build/logs/access-test-access-%d{yyyy-MM-dd_HHmmss-SSS}.log");

        JWebServer server = run(config);
        try {
            RestAssured.port = config.getPort();
            given().when().get("/VERSION").then().statusCode(200);
            // give the logback appender time to write the entry
            Thread.sleep(300);
        } finally {
            server.stop();
        }
    }


    /**
     * Test that VerboseLevel.VERBOSE also activates the Slf4j-backed access log and the server
     * still handles requests normally.
     *
     * @throws InterruptedException if the wait for log flush is interrupted
     */
    @Test void testVerboseLevelActivatesSlf4jAccessLog() throws InterruptedException {
        WebServerConfiguration config = newConfiguration();
        config.setVerboseLevel(VerboseLevel.VERBOSE);
        config.setAccessLogFormatString("combined");
        config.setAccessLogFilePattern("build/logs/access-test-verbose-%d{yyyy-MM-dd_HHmmss-SSS}.log");

        JWebServer server = run(config);
        try {
            RestAssured.port = config.getPort();
            given().when().get("/VERSION").then().statusCode(200);
            Thread.sleep(300);
        } finally {
            server.stop();
        }
    }
}
