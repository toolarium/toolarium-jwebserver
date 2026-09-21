/*
 * JWebServerDirectoryListingTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.resource;

import static io.restassured.RestAssured.given;

import com.github.toolarium.jwebserver.AbstractJWebServerTest;
import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;


/**
 * Tests for directory listing behaviour.
 *
 * @author patrick
 */
public class JWebServerDirectoryListingTest extends AbstractJWebServerTest {

    /**
     * Test that accessing a directory returns 403 when listing is disabled (default).
     */
    @Test void testDirectoryListingDisabledByDefault() {
        WebServerConfiguration configuration = newConfiguration();
        configuration.getResourceServerConfiguration().setDirectory("src/test/resources");
        run(configuration);

        RestAssured.port = configuration.getPort();
        given().when().get("/mypath").then().statusCode(403);
        given().when().get("/mypath/").then().statusCode(403);
    }


    /**
     * Test that accessing a directory returns 200 when listing is enabled.
     */
    @Test void testDirectoryListingEnabled() {
        WebServerConfiguration configuration = newConfiguration();
        configuration.getResourceServerConfiguration().setDirectory("src/test/resources");
        configuration.getResourceServerConfiguration().setDirectoryListingEnabled(Boolean.TRUE);
        run(configuration);

        RestAssured.port = configuration.getPort();
        given().when().get("/").then().statusCode(200);
        given().when().get("/mypath").then().statusCode(200);
        given().when().get("/mypath/").then().statusCode(200);
    }


    /**
     * Test that files are still accessible when listing is enabled.
     */
    @Test void testFilesAccessibleWithListingEnabled() {
        WebServerConfiguration configuration = newConfiguration();
        configuration.getResourceServerConfiguration().setDirectory("src/test/resources");
        configuration.getResourceServerConfiguration().setDirectoryListingEnabled(Boolean.TRUE);
        run(configuration);

        RestAssured.port = configuration.getPort();
        given().when().get("/testfile.json").then().statusCode(200);
    }
}
