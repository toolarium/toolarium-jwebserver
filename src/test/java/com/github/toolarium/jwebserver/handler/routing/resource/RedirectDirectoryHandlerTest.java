/*
 * RedirectDirectoryHandlerTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.handler.routing.resource;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.toolarium.jwebserver.AbstractJWebServerTest;
import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import io.restassured.RestAssured;
import io.undertow.Undertow;
import io.undertow.util.StatusCodes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


/**
 * Tests for RedirectDirectoryHandler: verifies the redirect logic when a request path
 * does not start with the configured resource path.
 *
 * @author patrick
 */
public class RedirectDirectoryHandlerTest extends AbstractJWebServerTest {
    private Undertow server;
    private int port;


    /**
     * Starts a minimal Undertow server wired directly with RedirectDirectoryHandler.
     * The next handler always returns 200 so we can distinguish "redirect fired" (3xx)
     * from "redirect skipped" (200).
     */
    @BeforeEach void startServer() {
        port = getNewPort();
        WebServerConfiguration config = new WebServerConfiguration();
        config.setResourcePath("/app");

        server = Undertow.builder()
                .addHttpListener(port, "localhost",
                        new RedirectDirectoryHandler(config, exchange -> exchange.setStatusCode(StatusCodes.OK)))
                .build();
        server.start();
    }


    /**
     * Stops the server after each test.
     */
    @AfterEach void stopServer() {
        if (server != null) {
            server.stop();
        }
    }


    /**
     * Test that a GET request whose path does not start with the resource path and
     * does not end with "/" is redirected with 302 FOUND.
     */
    @Test void testGetRequestToNonMatchingPathRedirects302() {
        RestAssured.port = port;
        // "/other" does not start with "/app/" → redirect; no trailing slash → 302 FOUND
        int status = given().redirects().follow(false).when().get("/other").getStatusCode();
        assertEquals(StatusCodes.FOUND, status);
    }


    /**
     * Test that a POST request whose path does not start with the resource path and
     * does not end with "/" is redirected with 307 TEMPORARY_REDIRECT.
     */
    @Test void testPostRequestToNonMatchingPathRedirects307() {
        RestAssured.port = port;
        // POST + redirect → 307 TEMPORARY_REDIRECT
        int status = given().redirects().follow(false).when().post("/other").getStatusCode();
        assertEquals(StatusCodes.TEMPORARY_REDIRECT, status);
    }


    /**
     * Test that a GET request whose path starts with the resource path is forwarded
     * to the next handler (returns 200, no redirect).
     */
    @Test void testGetRequestMatchingResourcePathIsNotRedirected() {
        RestAssured.port = port;
        // "/app/file.json" starts with "/app/" → no redirect → next handler returns 200
        given().when().get("/app/file.json").then().statusCode(StatusCodes.OK);
    }


    /**
     * Test that the redirect response includes a Location header pointing to the
     * request path with a trailing slash appended.
     */
    @Test void testRedirectLocationHeaderEndsWithSlash() {
        RestAssured.port = port;
        String location = given().redirects().follow(false)
                .when().get("/other")
                .getHeader("Location");
        assertEquals(true, location != null && location.endsWith("/other/"),
                "Location header should end with '/other/' but was: " + location);
    }
}
