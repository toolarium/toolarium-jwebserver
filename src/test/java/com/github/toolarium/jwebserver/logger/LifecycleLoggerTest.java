/*
 * LifecycleLoggerTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.toolarium.common.security.SecuredValueFactory;
import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import java.util.Collections;
import org.junit.jupiter.api.Test;


/**
 * Tests for LifecycleLogger.
 *
 * @author patrick
 */
public class LifecycleLoggerTest {

    /**
     * Test prepareResourcePath returns "/" for the default resource path "/".
     */
    @Test void testPrepareResourcePathDefaultSlash() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        // default resourcePath is "/"
        assertEquals("/", logger.prepareResourcePath(config));
    }


    /**
     * Test prepareResourcePath appends a trailing slash when missing.
     */
    @Test void testPrepareResourcePathAddsTrailingSlash() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.setResourcePath("/myapp");
        assertEquals("/myapp/", logger.prepareResourcePath(config));
    }


    /**
     * Test prepareResourcePath adds both a leading and a trailing slash when both are missing.
     */
    @Test void testPrepareResourcePathAddsLeadingAndTrailingSlash() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        // setter stores value without a leading slash when passed one without
        config.setResourcePath("myapp");
        assertEquals("/myapp/", logger.prepareResourcePath(config));
    }


    /**
     * Test prepareResourcePath leaves an already-correct path unchanged.
     */
    @Test void testPrepareResourcePathAlreadyCorrect() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        // setResourcePath strips the trailing slash, but prepareResourcePath adds it back
        config.setResourcePath("/api/");
        assertEquals("/api/", logger.prepareResourcePath(config));
    }


    /**
     * Test prepareServerStartup with null listener list contains the Resource section.
     */
    @Test void testPrepareServerStartupNullListenerContainsResource() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.getResourceServerConfiguration().setDirectory("src/test/resources");
        String output = logger.prepareServerStartup(config, null);
        assertNotNull(output);
        assertTrue(output.contains("Resource"));
    }


    /**
     * Test prepareServerStartup in proxy mode contains the Proxy section and no Resource section.
     */
    @Test void testPrepareServerStartupProxyMode() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.getProxyServerConfiguration().setProxyHostNames("http://backend:8080");
        String output = logger.prepareServerStartup(config, null);
        assertNotNull(output);
        assertTrue(output.contains("Proxy"));
        assertFalse(output.contains("Resource"));
    }


    /**
     * Test prepareServerStartup with a non-null listener list and health check enabled
     * contains the Health section.
     */
    @Test void testPrepareServerStartupHealthSectionPresent() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.setHealthPath("/q/health");
        String output = logger.prepareServerStartup(config, Collections.emptyList());
        assertNotNull(output);
        assertTrue(output.contains("Health"));
    }


    /**
     * Test prepareServerStartup with health check disabled does not contain a Health section.
     */
    @Test void testPrepareServerStartupNoHealthSectionWhenDisabled() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.setHealthPath(null);
        String output = logger.prepareServerStartup(config, Collections.emptyList());
        assertFalse(output.contains("Health"));
    }


    /**
     * Test prepareServerStartup with basic authentication enabled contains the Basic Auth section.
     */
    @Test void testPrepareServerStartupBasicAuthSection() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.setBasicAuthentication(SecuredValueFactory.getInstance().createSecret("user:pass".toCharArray()));
        String output = logger.prepareServerStartup(config, Collections.emptyList());
        assertTrue(output.contains("Basic Auth"));
    }


    /**
     * Test prepareServerStartup with directory listing enabled contains the Listing section.
     */
    @Test void testPrepareServerStartupListingSection() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.getResourceServerConfiguration().setDirectoryListingEnabled(Boolean.TRUE);
        String output = logger.prepareServerStartup(config, Collections.emptyList());
        assertTrue(output.contains("Listing"));
    }


    /**
     * Test prepareServerStartup includes the webserver name in the title when set.
     */
    @Test void testPrepareServerStartupContainsWebserverName() {
        LifecycleLogger logger = new LifecycleLogger();
        WebServerConfiguration config = new WebServerConfiguration();
        config.setWebserverName("MyServer");
        String output = logger.prepareServerStartup(config, null);
        assertTrue(output.contains("MyServer"));
    }


    /**
     * Test preapreThrowable returns a non-blank string for a given exception.
     */
    @Test void testPreapreThrowableReturnsNonBlank() {
        LifecycleLogger logger = new LifecycleLogger();
        RuntimeException ex = new RuntimeException("test error");
        String result = logger.preapreThrowable(ex);
        assertNotNull(result);
        assertFalse(result.isBlank());
    }


    /**
     * Test getColorScheme returns a non-null value after default construction.
     */
    @Test void testGetColorSchemeNotNull() {
        LifecycleLogger logger = new LifecycleLogger();
        assertNotNull(logger.getColorScheme());
    }
}
