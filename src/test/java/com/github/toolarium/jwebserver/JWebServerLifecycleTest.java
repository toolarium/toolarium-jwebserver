/*
 * JWebServerLifecycleTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import org.junit.jupiter.api.Test;


/**
 * Tests for JWebServer lifecycle: isRunning, start, stop.
 *
 * @author patrick
 */
public class JWebServerLifecycleTest extends AbstractJWebServerTest {

    /**
     * Test isRunning returns false before the server is started.
     */
    @Test void testIsRunningFalseBeforeStart() {
        JWebServer server = new JWebServer();
        server.setConfiguration(newConfiguration());
        assertFalse(server.isRunning());
    }


    /**
     * Test isRunning returns true after run() is called.
     */
    @Test void testIsRunningTrueAfterRun() {
        WebServerConfiguration config = newConfiguration();
        JWebServer server = run(config);
        try {
            assertTrue(server.isRunning());
        } finally {
            server.stop();
        }
    }


    /**
     * Test isRunning returns false after stop() is called.
     */
    @Test void testIsRunningFalseAfterStop() {
        WebServerConfiguration config = newConfiguration();
        JWebServer server = run(config);
        server.stop();
        assertFalse(server.isRunning());
    }


    /**
     * Test that calling start() on an already running server is a no-op (logs warning, does not throw).
     */
    @Test void testDoubleStartIsNoOp() {
        WebServerConfiguration config = newConfiguration();
        JWebServer server = run(config);
        try {
            server.start();
            assertTrue(server.isRunning());
        } finally {
            server.stop();
        }
    }


    /**
     * Test that calling stop() on an already stopped server is a no-op (logs warning, does not throw).
     */
    @Test void testDoubleStopIsNoOp() {
        WebServerConfiguration config = newConfiguration();
        JWebServer server = run(config);
        server.stop();
        server.stop();
        assertFalse(server.isRunning());
    }


    /**
     * Test hasError returns true when the server fails to start due to an invalid SSL keystore.
     *
     * @throws IOException in case of an I/O error creating the temp keystore file
     */
    @Test void testHasErrorAfterFailedSSLStart() throws IOException {
        File badKeystore = File.createTempFile("bad-ks", ".p12");
        badKeystore.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(badKeystore)) {
            fos.write(new byte[]{0x00, 0x01, 0x02});
        }

        // secure port only — no HTTP fallback — forces an early return on SSL failure
        WebServerConfiguration config = new WebServerConfiguration();
        config.setSecurePort(getNewPort());
        config.getSSLServerConfiguration().setKeyStoreFile(badKeystore.getAbsolutePath());

        JWebServer server = new JWebServer();
        server.setConfiguration(config);
        server.run();

        assertTrue(server.hasError());
        assertFalse(server.isRunning());
    }
}
