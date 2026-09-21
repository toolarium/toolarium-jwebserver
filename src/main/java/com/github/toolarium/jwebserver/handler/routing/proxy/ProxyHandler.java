/*
 * ProxyHandler.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.handler.routing.proxy;

import com.github.toolarium.jwebserver.config.IProxyServerConfiguration;
import com.github.toolarium.jwebserver.config.IWebServerConfiguration;
import io.undertow.UndertowOptions;
import io.undertow.protocols.ssl.UndertowXnioSsl;
import io.undertow.server.handlers.proxy.LoadBalancingProxyClient;
import java.net.URI;
import java.net.URISyntaxException;
import javax.net.ssl.SSLContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xnio.OptionMap;
import org.xnio.Xnio;


/**
 * Defines the proxy handler
 * @author patrick
 */
public final class ProxyHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ProxyHandler.class);

    
    /**
     * Constructor for ProxyHandler
     */
    private ProxyHandler() {
        // NOP
    }

    
    /**
     * Get the proxy handler
     *
     * @param webServerConfiguration the configuration
     * @return the proxy handler
     */
    public static io.undertow.server.handlers.proxy.ProxyHandler createProxyHandler(final IWebServerConfiguration webServerConfiguration) {
        IProxyServerConfiguration configuration = webServerConfiguration.getProxyServerConfiguration();
        LoadBalancingProxyClient loadBalancer = new LoadBalancingProxyClient()
                .setConnectionsPerThread(configuration.getConnectionsPerThread()); // TODO: timeToLive .setTtl(timeToLive)

        String[] hostNames = configuration.getProxyHostNames();
        int addedHostCount = 0;
        if (hostNames != null && hostNames.length > 0) {
            for (String hostName : hostNames) {
                if (hostName != null && !hostName.isBlank()) {
                    try {
                        URI uri = new URI(hostName);
                        if (uri.getScheme() == null || uri.getScheme().isBlank()) {
                            LOG.warn("Could not found schema in uri [{}], skipping!", hostName);
                            continue;
                        }
                        if (uri.getHost() == null || uri.getHost().isBlank()) {
                            LOG.warn("Could not found host in uri [{}], skipping!", hostName);
                            continue;
                        }

                        SSLContext sslContext = null;
                        if ("https".equalsIgnoreCase(uri.getScheme())) {
                            try {
                                sslContext = webServerConfiguration.getSSLServerConfiguration().getSSLContext();
                            } catch (Exception e) {
                                if (configuration.proxySslFallback()) {
                                    loadBalancer.addHost(uri);
                                    addedHostCount++;
                                    LOG.warn("Could not initialize the SSL context for [{}], falling back to unencrypted connection: {}", hostName, e.getMessage(), e);
                                } else {
                                    LOG.warn("Could not initialize the SSL context for [{}], skipping host: {}", hostName, e.getMessage(), e);
                                    continue;
                                }
                            }
                        }

                        if (sslContext != null) {
                            loadBalancer.addHost(uri, null, new UndertowXnioSsl(Xnio.getInstance(), OptionMap.EMPTY, sslContext), OptionMap.create(UndertowOptions.ENABLE_HTTP2, true));
                            addedHostCount++;
                        } else if (sslContext == null && !"https".equalsIgnoreCase(uri.getScheme())) {
                            loadBalancer.addHost(uri);
                            addedHostCount++;
                        }
                    } catch (URISyntaxException e) {
                        LOG.warn("Could not parse uri: {}", hostName);
                    }
                }
            }
        }
        if (addedHostCount == 0) {
            LOG.warn("Proxy mode is active but no valid backend host was registered. All proxied requests will return 503.");
        }
        
        return io.undertow.server.handlers.proxy.ProxyHandler.builder()
                .setProxyClient(loadBalancer)
                .setMaxRequestTime(configuration.getMaxRequestTime())
                .setReuseXForwarded(configuration.reuseXForwarded())
                .setRewriteHostHeader(configuration.rewriteHostHeader())
                //.addRequestHeader(Headers.SSL_CLIENT_CERT, "%{SSL_CLIENT_CERT}", ProxyHandler.class.getClassLoader()) // ExchangeAttributes.constant(
                //.addRequestHeader(Headers.SSL_CIPHER, "%{SSL_CIPHER}", ProxyHandler.class.getClassLoader())
                //.addRequestHeader(Headers.SSL_SESSION_ID, "%{SSL_SESSION_ID}", ProxyHandler.class.getClassLoader())
                .build();
    }
}
