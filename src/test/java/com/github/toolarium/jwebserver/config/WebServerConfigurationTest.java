/*
 * WebServerConfigurationTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.toolarium.common.security.ISecuredSecretValue;
import com.github.toolarium.common.security.SecuredValueFactory;
import com.github.toolarium.jwebserver.logger.VerboseLevel;
import org.junit.jupiter.api.Test;


/**
 * Tests for WebServerConfiguration copy constructor and toString masking.
 *
 * @author patrick
 */
public class WebServerConfigurationTest {

    /**
     * Test toString masks basicAuthentication value as ***.
     */
    @Test void testToStringMasksBasicAuthentication() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setBasicAuthentication(SecuredValueFactory.getInstance().createSecret("admin:secret".toCharArray()));

        String result = config.toString();
        assertFalse(result.contains("admin"));
        assertFalse(result.contains("secret"));
        assertTrue(result.contains("***"));
    }


    /**
     * Test toString shows null when no basicAuthentication is set.
     */
    @Test void testToStringNullBasicAuthentication() {
        WebServerConfiguration config = new WebServerConfiguration();
        String result = config.toString();
        assertTrue(result.contains("basicAuthentication=null"));
    }


    /**
     * Test copy constructor propagates basicAuthentication.
     */
    @Test void testCopyConstructorPropagatesBasicAuthentication() {
        WebServerConfiguration original = new WebServerConfiguration();
        original.setBasicAuthentication(SecuredValueFactory.getInstance().createSecret("user:pass".toCharArray()));

        WebServerConfiguration copy = new WebServerConfiguration(original);

        assertTrue(copy.hasBasicAuthentication());
        assertNotNull(copy.getBasicAuthentication());
    }


    /**
     * Test copy constructor creates independent ISecuredSecretValue instances (deep copy).
     */
    @Test void testCopyConstructorDeepCopiesBasicAuthentication() {
        WebServerConfiguration original = new WebServerConfiguration();
        original.setBasicAuthentication(SecuredValueFactory.getInstance().createSecret("user:pass".toCharArray()));

        WebServerConfiguration copy = new WebServerConfiguration(original);

        ISecuredSecretValue originalSecret = original.getBasicAuthentication();
        ISecuredSecretValue copySecret = copy.getBasicAuthentication();

        assertNotNull(originalSecret);
        assertNotNull(copySecret);
        // deep copy: different instances, not the same reference
        assertNotSame(originalSecret, copySecret);
    }


    /**
     * Test copy constructor with null basicAuthentication.
     */
    @Test void testCopyConstructorNullBasicAuthentication() {
        WebServerConfiguration original = new WebServerConfiguration();
        original.setBasicAuthentication(null);

        WebServerConfiguration copy = new WebServerConfiguration(original);

        assertFalse(copy.hasBasicAuthentication());
        assertNull(copy.getBasicAuthentication());
    }


    /**
     * Test copy constructor propagates SSLServerConfiguration as independent copy.
     */
    @Test void testCopyConstructorDeepCopiesSSLConfig() {
        WebServerConfiguration original = new WebServerConfiguration();
        original.getSSLServerConfiguration().setKeyStoreAlias("myalias");

        WebServerConfiguration copy = new WebServerConfiguration(original);

        // same value
        assertTrue("myalias".equals(copy.getSSLServerConfiguration().getKeyStoreAlias()));
        // different instance
        assertNotSame(original.getSSLServerConfiguration(), copy.getSSLServerConfiguration());
    }


    /**
     * Test setWebserverName — null and blank are no-ops, non-blank is set.
     */
    @Test void testSetWebserverName() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setWebserverName("myserver");
        assertEquals("myserver", config.getWebserverName());

        config.setWebserverName(null);
        assertEquals("myserver", config.getWebserverName());

        config.setWebserverName("  ");
        assertEquals("myserver", config.getWebserverName());
    }


    /**
     * Test setHostname — null and blank are no-ops, non-blank is set.
     */
    @Test void testSetHostname() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setHostname("127.0.0.1");
        assertEquals("127.0.0.1", config.getHostname());

        config.setHostname(null);
        assertEquals("127.0.0.1", config.getHostname());

        config.setHostname("  ");
        assertEquals("127.0.0.1", config.getHostname());
    }


    /**
     * Test setIoThreads also auto-sets workerThreads to ioThreads * 8.
     */
    @Test void testSetIoThreadsAlsoSetsWorkerThreads() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setIoThreads(2);
        assertEquals(2, config.getIoThreads());
        assertEquals(16, config.getWorkerThreads());
    }


    /**
     * Test setResourcePath strips a trailing slash.
     */
    @Test void testSetResourcePathStripsTrailingSlash() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setResourcePath("/myapp/");
        assertEquals("/myapp", config.getResourcePath());
    }


    /**
     * Test hasHealthCheck returns false when healthPath is blank.
     */
    @Test void testHasHealthCheckFalseForBlankPath() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setHealthPath("  ");
        assertFalse(config.hasHealthCheck());
    }


    /**
     * Test hasHealthCheck returns true when healthPath is non-blank.
     */
    @Test void testHasHealthCheckTrueForNonBlankPath() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setHealthPath("/q/health");
        assertTrue(config.hasHealthCheck());
    }


    /**
     * Test isProxyServer returns false by default.
     */
    @Test void testIsProxyServerFalseByDefault() {
        WebServerConfiguration config = new WebServerConfiguration();
        assertFalse(config.isProxyServer());
    }


    /**
     * Test isProxyServer returns true when proxy host names are configured.
     */
    @Test void testIsProxyServerTrueWhenHostsConfigured() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.getProxyServerConfiguration().setProxyHostNames("http://backend:8080");
        assertTrue(config.isProxyServer());
    }


    /**
     * Test setVerboseLevel — null is a no-op, non-null is set.
     */
    @Test void testSetVerboseLevel() {
        WebServerConfiguration config = new WebServerConfiguration();
        config.setVerboseLevel(VerboseLevel.NONE);
        assertEquals(VerboseLevel.NONE, config.getVerboseLevel());

        config.setVerboseLevel(null);
        assertEquals(VerboseLevel.NONE, config.getVerboseLevel());
    }
}
