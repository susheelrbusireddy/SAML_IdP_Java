package com.saml.idp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "saml.idp")
public class SamlIdpProperties {

    private String defaultIssuer = "https://idp.example.com/";
    private int assertionExpirationMinutes = 5;
    private String defaultAudience = "Audience";
    private String defaultRecipient = "Recipient";
    private Keystore keystore = new Keystore();
    private Metadata metadata = new Metadata();

    public String getDefaultIssuer() {
        return defaultIssuer;
    }

    public void setDefaultIssuer(String defaultIssuer) {
        this.defaultIssuer = defaultIssuer;
    }

    public int getAssertionExpirationMinutes() {
        return assertionExpirationMinutes;
    }

    public void setAssertionExpirationMinutes(int assertionExpirationMinutes) {
        this.assertionExpirationMinutes = assertionExpirationMinutes;
    }

    public String getDefaultAudience() {
        return defaultAudience;
    }

    public void setDefaultAudience(String defaultAudience) {
        this.defaultAudience = defaultAudience;
    }

    public String getDefaultRecipient() {
        return defaultRecipient;
    }

    public void setDefaultRecipient(String defaultRecipient) {
        this.defaultRecipient = defaultRecipient;
    }

    public Keystore getKeystore() {
        return keystore;
    }

    public void setKeystore(Keystore keystore) {
        this.keystore = keystore;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }

    public static class Metadata {
        /** Overrides defaultIssuer as the entityID in metadata. Falls back to defaultIssuer when blank. */
        private String entityId;
        /** Published as SingleSignOnService Location (HTTP-POST). Leave blank to omit the element. */
        private String ssoLocation;

        public String getEntityId() {
            return entityId;
        }

        public void setEntityId(String entityId) {
            this.entityId = entityId;
        }

        public String getSsoLocation() {
            return ssoLocation;
        }

        public void setSsoLocation(String ssoLocation) {
            this.ssoLocation = ssoLocation;
        }
    }

    public static class Keystore {
        private String path = "classpath:keys/idp-signing.p12";
        private String password = "changeit";
        private String alias = "idp-signing";

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getAlias() {
            return alias;
        }

        public void setAlias(String alias) {
            this.alias = alias;
        }
    }
}
