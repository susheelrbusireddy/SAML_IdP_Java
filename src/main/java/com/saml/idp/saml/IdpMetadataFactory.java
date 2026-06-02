package com.saml.idp.saml;

import com.saml.idp.config.SamlIdpProperties;
import net.shibboleth.shared.xml.SerializeSupport;
import org.opensaml.core.xml.config.XMLObjectProviderRegistrySupport;
import org.opensaml.core.xml.io.MarshallingException;
import org.opensaml.saml.common.xml.SAMLConstants;
import org.opensaml.saml.saml2.metadata.*;
import org.opensaml.security.credential.UsageType;
import org.opensaml.security.x509.X509Credential;
import org.opensaml.xmlsec.signature.KeyInfo;
import org.opensaml.xmlsec.signature.X509Data;
import org.springframework.stereotype.Component;

import java.security.cert.CertificateEncodingException;
import java.util.Base64;

/**
 * Builds a SAML 2.0 IdP EntityDescriptor (metadata XML).
 *
 * The metadata describes:
 *   - the IdP entityID
 *   - the signing certificate (so the SP can verify SAML Responses)
 *   - the supported NameID formats
 *   - optionally a SingleSignOnService endpoint (for SP-initiated SSO)
 */
@Component
public class IdpMetadataFactory {

    private static final String NAMEID_UNSPECIFIED = "urn:oasis:names:tc:SAML:1.1:nameid-format:unspecified";
    private static final String NAMEID_EMAIL       = "urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress";
    private static final String NAMEID_TRANSIENT   = "urn:oasis:names:tc:SAML:2.0:nameid-format:transient";

    private final SamlIdpProperties properties;
    private final SigningCredentialService signingCredentialService;

    public IdpMetadataFactory(SamlIdpProperties properties, SigningCredentialService signingCredentialService) {
        this.properties = properties;
        this.signingCredentialService = signingCredentialService;
    }

    /**
     * Returns a pretty-printed XML string for the IdP metadata document.
     */
    public String buildMetadataXml() throws MarshallingException {
        EntityDescriptor entityDescriptor = buildEntityDescriptor();
        var marshaller = XMLObjectProviderRegistrySupport.getMarshallerFactory()
                .getMarshaller(entityDescriptor);
        if (marshaller == null) {
            throw new MarshallingException("No marshaller found for EntityDescriptor");
        }
        var element = marshaller.marshall(entityDescriptor);
        return SerializeSupport.prettyPrintXML(element);
    }

    private EntityDescriptor buildEntityDescriptor() {
        EntityDescriptor ed = OpenSamlUtils.buildSamlObject(EntityDescriptor.class);
        ed.setEntityID(resolveEntityId());
        ed.getRoleDescriptors().add(buildIdpSSODescriptor());
        return ed;
    }

    private IDPSSODescriptor buildIdpSSODescriptor() {
        IDPSSODescriptor descriptor = OpenSamlUtils.buildSamlObject(IDPSSODescriptor.class);
        descriptor.addSupportedProtocol(SAMLConstants.SAML20P_NS);
        descriptor.setWantAuthnRequestsSigned(false);

        descriptor.getKeyDescriptors().add(buildSigningKeyDescriptor());

        for (String format : new String[]{NAMEID_UNSPECIFIED, NAMEID_EMAIL, NAMEID_TRANSIENT}) {
            NameIDFormat nameIDFormat = OpenSamlUtils.buildSamlObject(NameIDFormat.class);
            nameIDFormat.setURI(format);
            descriptor.getNameIDFormats().add(nameIDFormat);
        }

        String ssoLocation = properties.getMetadata().getSsoLocation();
        if (ssoLocation != null && !ssoLocation.isBlank()) {
            SingleSignOnService sso = OpenSamlUtils.buildSamlObject(SingleSignOnService.class);
            sso.setBinding(SAMLConstants.SAML2_POST_BINDING_URI);
            sso.setLocation(ssoLocation.trim());
            descriptor.getSingleSignOnServices().add(sso);
        }

        return descriptor;
    }

    private KeyDescriptor buildSigningKeyDescriptor() {
        X509Credential x509Credential = (X509Credential) signingCredentialService.getSigningCredential();
        java.security.cert.X509Certificate cert = x509Credential.getEntityCertificate();

        try {
            String certBase64 = Base64.getMimeEncoder(64, new byte[]{'\n'})
                    .encodeToString(cert.getEncoded());

            org.opensaml.xmlsec.signature.X509Certificate x509CertElement =
                    OpenSamlUtils.buildSamlObject(org.opensaml.xmlsec.signature.X509Certificate.class);
            x509CertElement.setValue(certBase64);

            X509Data x509Data = OpenSamlUtils.buildSamlObject(X509Data.class);
            x509Data.getX509Certificates().add(x509CertElement);

            KeyInfo keyInfo = OpenSamlUtils.buildSamlObject(KeyInfo.class);
            keyInfo.getX509Datas().add(x509Data);

            KeyDescriptor keyDescriptor = OpenSamlUtils.buildSamlObject(KeyDescriptor.class);
            keyDescriptor.setUse(UsageType.SIGNING);
            keyDescriptor.setKeyInfo(keyInfo);

            return keyDescriptor;
        } catch (CertificateEncodingException e) {
            throw new IllegalStateException("Failed to encode signing certificate for metadata", e);
        }
    }

    private String resolveEntityId() {
        String id = properties.getMetadata().getEntityId();
        return (id != null && !id.isBlank()) ? id.trim() : properties.getDefaultIssuer();
    }
}
