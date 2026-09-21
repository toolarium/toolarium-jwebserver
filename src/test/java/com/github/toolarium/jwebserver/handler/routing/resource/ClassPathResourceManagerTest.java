/*
 * ClassPathResourceManagerTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.handler.routing.resource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/**
 * Unit tests for path traversal protection in {@link ClassPathResourceManager}.
 *
 * @author patrick
 */
public class ClassPathResourceManagerTest {
    private ClassPathResourceManager manager;


    /**
     * Set up
     */
    @BeforeEach
    void setUp() {
        WebServerConfiguration config = new WebServerConfiguration();
        manager = new ClassPathResourceManager(config, ClassPathResourceManagerTest.class.getClassLoader(), "");
    }


    /**
     * A literal dotdot segment must be rejected before canonicalization.
     *
     * @throws Exception on I/O error
     */
    @Test void testLiteralDotDotIsBlocked() throws Exception {
        assertNull(manager.getResource("/../etc/passwd"));
    }


    /**
     * A mid-path dotdot segment must also be rejected.
     *
     * @throws Exception on I/O error
     */
    @Test void testMidPathDotDotIsBlocked() throws Exception {
        assertNull(manager.getResource("/mypath/../../etc/passwd"));
    }


    /**
     * A path without dotdot must resolve normally — root file.
     *
     * @throws Exception on I/O error
     */
    @Test void testNormalRootFileIsResolved() throws Exception {
        assertNotNull(manager.getResource("/testfile.json"));
    }


    /**
     * A path without dotdot must resolve normally — subdirectory file.
     *
     * @throws Exception on I/O error
     */
    @Test void testNormalSubdirectoryFileIsResolved() throws Exception {
        assertNotNull(manager.getResource("/mypath/index.json"));
    }


    /**
     * A path without dotdot must resolve normally — nested subdirectory file.
     *
     * @throws Exception on I/O error
     */
    @Test void testNormalNestedFileIsResolved() throws Exception {
        assertNotNull(manager.getResource("/mypath/subpath/my.json"));
    }
}
