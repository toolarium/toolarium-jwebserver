/*
 * BasicAuthenticationHandler.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.handler.auth;

import com.github.toolarium.common.security.ISecuredSecretValue;
import com.github.toolarium.jwebserver.config.IWebServerConfiguration;
import io.undertow.security.api.AuthenticationMechanism;
import io.undertow.security.api.AuthenticationMode;
import io.undertow.security.handlers.AuthenticationCallHandler;
import io.undertow.security.handlers.AuthenticationConstraintHandler;
import io.undertow.security.handlers.AuthenticationMechanismsHandler;
import io.undertow.security.handlers.SecurityInitialHandler;
import io.undertow.security.idm.IdentityManager;
import io.undertow.security.impl.BasicAuthenticationMechanism;
import io.undertow.server.HttpHandler;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



/**
 * Basic authentication utility
 * 
 * @author patrick
 */
public final class BasicAuthenticationHttpHandler {
    
    /**
     * Constructor
     */
    private BasicAuthenticationHttpHandler() {
        // NOP
    }

    
    /**
     * Add basic authentication
     *
     * @param webServerConfiguration the web server configuration
     * @param handlerToWrap the handler to wrap
     * @return the handler
     */
    public static HttpHandler addHandler(final IWebServerConfiguration webServerConfiguration, final HttpHandler handlerToWrap) {
        final Map<String, char[]> users = new HashMap<>(1);
        ISecuredSecretValue basicAuth = webServerConfiguration.getBasicAuthentication();
        if (webServerConfiguration.hasBasicAuthentication() && basicAuth != null) {
            basicAuth.useChars(chars -> {
                int idx = -1;
                for (int i = 0; i < chars.length; i++) {
                    if (chars[i] == ':') {
                        idx = i;
                        break;
                    }
                }
                if (idx > 0) {
                    String user = new String(chars, 0, idx).trim();
                    char[] pass = new char[chars.length - idx - 1];
                    System.arraycopy(chars, idx + 1, pass, 0, pass.length);
                    users.put(user, pass);
                }
                return null;
            });
        }
        
        return addHandler(webServerConfiguration, handlerToWrap, "", new MemoryIdentityManager(users));
    }

    
    /**
     * Add basic authentication
     *
     * @param webServerConfiguration the web server configuration
     * @param handlerToWrap the handler to wrap
     * @param realmName the realm name
     * @param identityManager the idendity provider
     * @return the handler
     */
    public static HttpHandler addHandler(final IWebServerConfiguration webServerConfiguration,
                                         final HttpHandler handlerToWrap, 
                                         final String realmName,
                                         final IdentityManager identityManager) {
        HttpHandler handler = handlerToWrap;

        if (webServerConfiguration.hasBasicAuthentication()) {
            handler = new AuthenticationCallHandler(handler);
            handler = new AuthenticationConstraintHandler(handler);
            final List<AuthenticationMechanism> mechanisms = Collections.<AuthenticationMechanism>singletonList(new BasicAuthenticationMechanism(realmName));
            handler = new AuthenticationMechanismsHandler(handler, mechanisms);
            handler = new SecurityInitialHandler(AuthenticationMode.PRO_ACTIVE, identityManager, handler);
        }
        
        return handler;
    }
}
