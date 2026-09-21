/*
 * JWebServerProxyTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver;

import static io.restassured.RestAssured.given;

import com.github.toolarium.jwebserver.config.WebServerConfiguration;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;


/**
 * Integration tests for JWebServer proxy mode: one JWebServer instance acts as the backend,
 * a second instance proxies all requests to it.
 *
 * @author patrick
 */
public class JWebServerProxyTest extends AbstractJWebServerTest {

    /**
     * Test that the proxy forwards a request to the backend and returns the response.
     */
    @Test void testProxyForwardsRequestToBackend() {
        // backend: serves static files from the test resources directory
        WebServerConfiguration backendConfig = newConfiguration();
        backendConfig.getResourceServerConfiguration().setDirectory("src/test/resources");
        JWebServer backend = run(backendConfig);

        // proxy: forwards every request to the backend
        WebServerConfiguration proxyConfig = newConfiguration();
        proxyConfig.getProxyServerConfiguration().setProxyHostNames("http://localhost:" + backendConfig.getPort());
        JWebServer proxy = run(proxyConfig);

        try {
            RestAssured.port = proxyConfig.getPort();
            given().when().get("/testfile.json").then().statusCode(200);
        } finally {
            proxy.stop();
            backend.stop();
        }
    }


    /**
     * Test that a request to a non-existent resource through the proxy returns 404.
     */
    @Test void testProxyReturns404ForMissingResource() {
        WebServerConfiguration backendConfig = newConfiguration();
        backendConfig.getResourceServerConfiguration().setDirectory("src/test/resources");
        JWebServer backend = run(backendConfig);

        WebServerConfiguration proxyConfig = newConfiguration();
        proxyConfig.getProxyServerConfiguration().setProxyHostNames("http://localhost:" + backendConfig.getPort());
        JWebServer proxy = run(proxyConfig);

        try {
            RestAssured.port = proxyConfig.getPort();
            given().when().get("/nonexistent.json").then().statusCode(404);
        } finally {
            proxy.stop();
            backend.stop();
        }
    }
}
