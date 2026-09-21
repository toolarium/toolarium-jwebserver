/*
 * PathResourceManagerTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.handler.routing.resource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/**
 * Unit tests for path traversal protection in {@link PathResourceManager}.
 *
 * @author patrick
 */
public class PathResourceManagerTest {
    private PathResourceManager manager;


    /**
     * Set up
     */
    @BeforeEach
    void setUp() {
        WebServerConfiguration config = new WebServerConfiguration();
        manager = new PathResourceManager(config, Paths.get("src/test/resources").toAbsolutePath(), 1024);
    }


    /**
     * A literal dotdot segment must be rejected before canonicalization.
     */
    @Test void testLiteralDotDotIsBlocked() {
        assertNull(manager.getResource("/../build.gradle"));
    }


    /**
     * A mid-path dotdot segment must also be rejected.
     */
    @Test void testMidPathDotDotIsBlocked() {
        assertNull(manager.getResource("/mypath/../../build.gradle"));
    }


    /**
     * A path without dotdot must resolve normally — root file.
     */
    @Test void testNormalRootFileIsResolved() {
        assertNotNull(manager.getResource("/testfile.json"));
    }


    /**
     * A path without dotdot must resolve normally — subdirectory file.
     */
    @Test void testNormalSubdirectoryFileIsResolved() {
        assertNotNull(manager.getResource("/mypath/index.json"));
    }


    /**
     * A path without dotdot must resolve normally — nested subdirectory file.
     */
    @Test void testNormalNestedFileIsResolved() {
        assertNotNull(manager.getResource("/mypath/subpath/my.json"));
    }
}
