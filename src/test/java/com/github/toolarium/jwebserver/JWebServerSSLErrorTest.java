/*
 * JWebServerSSLErrorTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.jupiter.api.Test;


/**
 * Tests for JWebServer error handling.
 *
 * @author patrick
 */
public class JWebServerSSLErrorTest extends AbstractJWebServerTest {

    /**
     * Test that hasError is set when SSL port is configured with invalid keystore.
     *
     * @throws Exception in case of an I/O error creating the temp keystore file
     */
    @Test void testHasErrorOnSSLFailure() throws Exception {
        // A nonexistent file causes silent fallback to self-signed cert; we need a file
        // that exists but contains invalid keystore bytes to actually trigger an SSL error.
        File invalidKeystore = File.createTempFile("invalid", ".p12");
        invalidKeystore.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(invalidKeystore)) {
            fos.write("not a valid keystore".getBytes());
        }

        WebServerConfiguration configuration = newConfiguration();
        configuration.setSecurePort(getNewPort());
        configuration.getSSLServerConfiguration().setKeyStoreFile(invalidKeystore.getAbsolutePath());

        JWebServer jwebServer = new JWebServer();
        jwebServer.setConfiguration(configuration);
        jwebServer.run();

        assertTrue(jwebServer.hasError());
    }


    /**
     * Test that hasError is false on successful startup.
     */
    @Test void testNoErrorOnNormalStartup() {
        WebServerConfiguration configuration = newConfiguration();
        JWebServer jwebServer = run(configuration);

        assertFalse(jwebServer.hasError());
    }


    /**
     * Test that server reports proxy mode correctly.
     */
    @Test void testProxyModeDetection() {
        WebServerConfiguration configuration = new WebServerConfiguration();
        assertFalse(configuration.isProxyServer());

        configuration.getProxyServerConfiguration().setProxyHostNames("http://localhost:9090");
        assertTrue(configuration.isProxyServer());
    }
}
