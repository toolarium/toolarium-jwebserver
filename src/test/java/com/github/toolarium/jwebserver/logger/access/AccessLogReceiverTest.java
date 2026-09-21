/*
 * AccessLogReceiverTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.logger.access;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;


/**
 * Unit tests for StdoutAccessLogReceiver and Slf4jAccessLogReceiver.
 *
 * @author patrick
 */
public class AccessLogReceiverTest {

    /**
     * Test StdoutAccessLogReceiver.logMessage() writes the message to stdout.
     */
    @Test void testStdoutAccessLogReceiverWritesToStdout() {
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        PrintStream originalOut = System.out; // CHECKSTYLE IGNORE THIS LINE
        System.setOut(new PrintStream(capture)); // CHECKSTYLE IGNORE THIS LINE
        try {
            new StdoutAccessLogReceiver().logMessage("GET /test HTTP/1.1 200");
        } finally {
            System.setOut(originalOut); // CHECKSTYLE IGNORE THIS LINE
        }
        assertTrue(capture.toString().contains("GET /test HTTP/1.1 200"));
    }


    /**
     * Test Slf4jAccessLogReceiver.logMessage() delegates to the SLF4J logger without throwing.
     */
    @Test void testSlf4jAccessLogReceiverDelegatesToLogger() {
        Slf4jAccessLogReceiver receiver = new Slf4jAccessLogReceiver(
                LoggerFactory.getLogger(AccessLogReceiverTest.class));
        // must not throw
        receiver.logMessage("POST /api HTTP/1.1 201");
    }
}
