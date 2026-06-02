package com.saml.idp.saml;

import com.saml.idp.config.SamlIdpProperties;
import org.opensaml.security.credential.Credential;
import org.opensaml.security.x509.BasicX509Credential;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

/**
 * Loads the PKCS#12 signing credential used to sign SAML assertions.
 */
public class SigningCredentialService {

    private final SamlIdpProperties properties;
    private final ResourceLoader resourceLoader;
    private volatile Credential credential;

    public SigningCredentialService(SamlIdpProperties properties) {
        this(properties, path -> {
            if (path.startsWith("classpath:")) {
                var stream = SigningCredentialService.class.getClassLoader()
                        .getResourceAsStream(path.substring("classpath:".length()));
                if (stream == null) {
                    throw new IllegalStateException("Keystore not found: " + path);
                }
                return stream;
            }
            throw new IllegalArgumentException("Unsupported keystore path: " + path);
        });
    }

    SigningCredentialService(SamlIdpProperties properties, ResourceLoader resourceLoader) {
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    public Credential getSigningCredential() {
        Credential local = credential;
        if (local == null) {
            synchronized (this) {
                local = credential;
                if (local == null) {
                    local = loadCredential();
                    credential = local;
                }
            }
        }
        return local;
    }

    private Credential loadCredential() {
        SamlIdpProperties.Keystore ks = properties.getKeystore();
        try (InputStream in = resourceLoader.getResource(ks.getPath())) {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(in, ks.getPassword().toCharArray());
            PrivateKey privateKey = (PrivateKey) keyStore.getKey(ks.getAlias(), ks.getPassword().toCharArray());
            X509Certificate certificate = (X509Certificate) keyStore.getCertificate(ks.getAlias());
            if (privateKey == null || certificate == null) {
                throw new IllegalStateException(
                        "Alias '" + ks.getAlias() + "' not found in keystore " + ks.getPath());
            }
            return new BasicX509Credential(certificate, privateKey);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load signing credential from " + ks.getPath(), e);
        }
    }

    @FunctionalInterface
    interface ResourceLoader {
        InputStream getResource(String path) throws Exception;
    }
}
