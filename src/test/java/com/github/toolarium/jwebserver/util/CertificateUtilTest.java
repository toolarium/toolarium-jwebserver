/*
 * CertificateUtilTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.github.toolarium.security.keystore.ISecurityManagerProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import javax.net.ssl.SSLContext;
import org.junit.jupiter.api.Test;


/**
 * Tests for CertificateUtil: self-signed certificate generation and SSL context creation.
 *
 * @author patrick
 */
public class CertificateUtilTest {

    /**
     * Test getSecurityManagerProvider with no keystore generates a self-signed certificate
     * and returns a non-null provider.
     *
     * @throws GeneralSecurityException if certificate generation fails
     * @throws IOException if a keystore file cannot be accessed
     */
    @Test void testGetSecurityManagerProviderSelfSigned() throws GeneralSecurityException, IOException {
        ISecurityManagerProvider provider = CertificateUtil.getInstance().getSecurityManagerProvider(
                null, null, "PKCS12", null, null);
        assertNotNull(provider);
    }


    /**
     * Test getSecurityManagerProvider with a non-existent keystore file falls back to
     * self-signed certificate generation.
     *
     * @throws GeneralSecurityException if certificate generation fails
     * @throws IOException if a keystore file cannot be accessed
     */
    @Test void testGetSecurityManagerProviderNonExistentFileFallsBackToSelfSigned()
            throws GeneralSecurityException, IOException {
        ISecurityManagerProvider provider = CertificateUtil.getInstance().getSecurityManagerProvider(
                null, "nonexistent-keystore-xyz.p12", "PKCS12", null, null);
        assertNotNull(provider);
    }


    /**
     * Test getSecurityManagerProvider throws when the keystore file exists but contains invalid bytes.
     *
     * @throws IOException if the temp file cannot be created
     */
    @Test void testGetSecurityManagerProviderInvalidKeyStoreThrows() throws IOException {
        File badKeystore = File.createTempFile("bad-ks-cert", ".p12");
        badKeystore.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(badKeystore)) {
            fos.write(new byte[]{0x00, 0x01, 0x02});
        }
        assertThrows(Exception.class, () ->
                CertificateUtil.getInstance().getSecurityManagerProvider(
                        null, badKeystore.getAbsolutePath(), "PKCS12", null, null));
    }


    /**
     * Test createSSLContext in normal mode (trustAnyCertificate = false) returns a
     * non-null TLS context.
     *
     * @throws GeneralSecurityException if context initialisation fails
     * @throws IOException if a keystore file cannot be accessed
     */
    @Test void testCreateSSLContextNormalMode() throws GeneralSecurityException, IOException {
        ISecurityManagerProvider provider = CertificateUtil.getInstance().getSecurityManagerProvider(
                null, null, "PKCS12", null, null);
        SSLContext ctx = CertificateUtil.getInstance().createSSLContext(provider, false);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());
    }


    /**
     * Test createSSLContext in trust-all mode (trustAnyCertificate = true) returns a
     * non-null TLS context.
     *
     * @throws GeneralSecurityException if context initialisation fails
     * @throws IOException if a keystore file cannot be accessed
     */
    @Test void testCreateSSLContextTrustAllMode() throws GeneralSecurityException, IOException {
        ISecurityManagerProvider provider = CertificateUtil.getInstance().getSecurityManagerProvider(
                null, null, "PKCS12", null, null);
        SSLContext ctx = CertificateUtil.getInstance().createSSLContext(provider, true);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());
    }
}
