package com.saml.idp.web;

import java.util.ArrayList;
import java.util.List;

public class SsoLaunchRequest {

    private String issuer;
    private String serviceProviderUrl;
    private String target;
    private String nameId;
    private String audience;
    private String recipient;
    private Integer assertionExpirationMinutes;
    private List<AttributeEntry> attributes = new ArrayList<>();

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getServiceProviderUrl() {
        return serviceProviderUrl;
    }

    public void setServiceProviderUrl(String serviceProviderUrl) {
        this.serviceProviderUrl = serviceProviderUrl;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getNameId() {
        return nameId;
    }

    public void setNameId(String nameId) {
        this.nameId = nameId;
    }

    public String getAudience() {
        return audience;
    }

    public void setAudience(String audience) {
        this.audience = audience;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public Integer getAssertionExpirationMinutes() {
        return assertionExpirationMinutes;
    }

    public void setAssertionExpirationMinutes(Integer assertionExpirationMinutes) {
        this.assertionExpirationMinutes = assertionExpirationMinutes;
    }

    public List<AttributeEntry> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<AttributeEntry> attributes) {
        this.attributes = attributes;
    }

    public static class AttributeEntry {
        private String name;
        private String value;
        private boolean submitNull;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public boolean isSubmitNull() {
            return submitNull;
        }

        public void setSubmitNull(boolean submitNull) {
            this.submitNull = submitNull;
        }
    }
}
