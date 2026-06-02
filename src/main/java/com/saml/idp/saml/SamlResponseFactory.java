package com.saml.idp.saml;

import com.saml.idp.config.SamlIdpProperties;
import com.saml.idp.web.SsoLaunchRequest;
import com.saml.idp.web.SsoLaunchRequest.AttributeEntry;
import net.shibboleth.shared.xml.SerializeSupport;
import org.opensaml.core.xml.config.XMLObjectProviderRegistrySupport;
import org.opensaml.core.xml.io.MarshallingException;
import org.opensaml.core.xml.schema.XSString;
import org.opensaml.core.xml.schema.impl.XSStringBuilder;
import org.opensaml.saml.common.SAMLVersion;
import org.opensaml.saml.saml2.core.*;
import org.opensaml.saml.saml2.core.impl.ResponseMarshaller;
import org.opensaml.security.credential.Credential;
import org.opensaml.xmlsec.signature.Signature;
import org.opensaml.xmlsec.signature.support.SignatureConstants;
import org.opensaml.xmlsec.signature.support.SignatureException;
import org.opensaml.xmlsec.signature.support.Signer;
import org.springframework.stereotype.Component;
import org.w3c.dom.Element;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.namespace.QName;

/**
 * Builds a signed SAML 2.0 Response for IdP-initiated HTTP POST,
 * matching the structure produced by the CoverMyMeds reference IdP.
 */
@Component
public class SamlResponseFactory {

    private static final String STATUS_SUCCESS = "urn:oasis:names:tc:SAML:2.0:status:Success";
    private static final String NAMEID_UNSPECIFIED = "urn:oasis:names:tc:SAML:1.1:nameid-format:unspecified";
    private static final String CONFIRMATION_METHOD = "urn:oasis:names:tc:SAML:2.0:cm:bearer";
    private static final String AUTHN_CONTEXT_CLASS = "urn:oasis:names:tc:SAML:2.0:ac:classes:unspecified";
    private static final String ATTR_NAME_FORMAT = "urn:oasis:names:tc:SAML:2.0:attrname-format:basic";

    private final SamlIdpProperties properties;
    private final SigningCredentialService signingCredentialService;

    public SamlResponseFactory(SamlIdpProperties properties, SigningCredentialService signingCredentialService) {
        this.properties = properties;
        this.signingCredentialService = signingCredentialService;
    }

    public String createBase64EncodedResponse(SsoLaunchRequest request) {
        try {
            String issuer = trimOrDefault(request.getIssuer(), properties.getDefaultIssuer());
            int expirationMinutes = request.getAssertionExpirationMinutes() != null
                    ? request.getAssertionExpirationMinutes()
                    : properties.getAssertionExpirationMinutes();
            String audience = trimOrDefault(request.getAudience(), properties.getDefaultAudience());
            String recipient = trimOrDefault(request.getRecipient(), properties.getDefaultRecipient());
            String nameId = request.getNameId() != null ? request.getNameId().trim() : "";

            Instant now = Instant.now();
            Instant expires = now.plusSeconds(expirationMinutes * 60L);

            Assertion assertion = buildAssertion(
                    issuer, audience, recipient, nameId, now, expires, request.getAttributes());

            Credential credential = signingCredentialService.getSigningCredential();
            Signature signature = buildSignature(credential);
            assertion.setSignature(signature);

            Response response = buildResponse(issuer, recipient, now, assertion);

            ResponseMarshaller responseMarshaller = new ResponseMarshaller();
            Element responseElement = responseMarshaller.marshall(response);
            Signer.signObject(signature);

            String xml = SerializeSupport.nodeToString(responseElement);
            return Base64.getEncoder().encodeToString(xml.getBytes(StandardCharsets.UTF_8));
        } catch (MarshallingException | SignatureException e) {
            throw new IllegalStateException("Failed to create SAML response", e);
        }
    }

    private Response buildResponse(String issuer, String destination, Instant issueInstant, Assertion assertion) {
        Response response = OpenSamlUtils.buildSamlObject(Response.class);
        response.setID(OpenSamlUtils.generateId());
        response.setVersion(SAMLVersion.VERSION_20);
        response.setIssueInstant(issueInstant);
        response.setDestination(destination.trim());
        response.setIssuer(buildIssuer(issuer));

        Status status = OpenSamlUtils.buildSamlObject(Status.class);
        StatusCode statusCode = OpenSamlUtils.buildSamlObject(StatusCode.class);
        statusCode.setValue(STATUS_SUCCESS);
        status.setStatusCode(statusCode);
        response.setStatus(status);

        response.getAssertions().add(assertion);
        return response;
    }

    private Assertion buildAssertion(
            String issuer,
            String audience,
            String recipient,
            String nameId,
            Instant now,
            Instant expires,
            List<AttributeEntry> attributes) {

        Assertion assertion = OpenSamlUtils.buildSamlObject(Assertion.class);
        String assertionId = OpenSamlUtils.generateId();
        assertion.setID(assertionId);
        assertion.setVersion(SAMLVersion.VERSION_20);
        assertion.setIssueInstant(now);
        assertion.setIssuer(buildIssuer(issuer));

        assertion.setSubject(buildSubject(nameId, recipient, expires));
        assertion.setConditions(buildConditions(audience, now, expires));
        assertion.getAuthnStatements().add(buildAuthnStatement(now, assertionId));
        assertion.getAttributeStatements().add(buildAttributeStatement(attributes));

        return assertion;
    }

    private Issuer buildIssuer(String value) {
        Issuer issuer = OpenSamlUtils.buildSamlObject(Issuer.class);
        issuer.setValue(value.trim());
        return issuer;
    }

    private Subject buildSubject(String nameIdValue, String recipient, Instant expires) {
        Subject subject = OpenSamlUtils.buildSamlObject(Subject.class);

        NameID nameId = OpenSamlUtils.buildSamlObject(NameID.class);
        nameId.setValue(nameIdValue);
        nameId.setFormat(NAMEID_UNSPECIFIED);
        subject.setNameID(nameId);

        SubjectConfirmation confirmation = OpenSamlUtils.buildSamlObject(SubjectConfirmation.class);
        confirmation.setMethod(CONFIRMATION_METHOD);

        SubjectConfirmationData data = OpenSamlUtils.buildSamlObject(SubjectConfirmationData.class);
        data.setNotOnOrAfter(expires);
        data.setRecipient(recipient.trim());
        confirmation.setSubjectConfirmationData(data);

        subject.getSubjectConfirmations().add(confirmation);
        return subject;
    }

    private Conditions buildConditions(String audience, Instant notBefore, Instant notOnOrAfter) {
        Conditions conditions = OpenSamlUtils.buildSamlObject(Conditions.class);
        conditions.setNotBefore(notBefore);
        conditions.setNotOnOrAfter(notOnOrAfter);

        AudienceRestriction restriction = OpenSamlUtils.buildSamlObject(AudienceRestriction.class);
        Audience audienceElement = OpenSamlUtils.buildSamlObject(Audience.class);
        audienceElement.setURI(audience.trim());
        restriction.getAudiences().add(audienceElement);
        conditions.getAudienceRestrictions().add(restriction);

        return conditions;
    }

    private AuthnStatement buildAuthnStatement(Instant authnInstant, String sessionIndex) {
        AuthnStatement authnStatement = OpenSamlUtils.buildSamlObject(AuthnStatement.class);
        authnStatement.setAuthnInstant(authnInstant);
        authnStatement.setSessionIndex(sessionIndex);

        AuthnContext authnContext = OpenSamlUtils.buildSamlObject(AuthnContext.class);
        AuthnContextClassRef classRef = OpenSamlUtils.buildSamlObject(AuthnContextClassRef.class);
        classRef.setURI(AUTHN_CONTEXT_CLASS);
        authnContext.setAuthnContextClassRef(classRef);
        authnStatement.setAuthnContext(authnContext);

        return authnStatement;
    }

    private AttributeStatement buildAttributeStatement(List<AttributeEntry> entries) {
        AttributeStatement statement = OpenSamlUtils.buildSamlObject(AttributeStatement.class);
        if (entries == null) {
            return statement;
        }
        for (AttributeEntry entry : entries) {
            if (entry.getName() == null || entry.getName().isBlank()) {
                continue;
            }
            Attribute attribute = OpenSamlUtils.buildSamlObject(Attribute.class);
            attribute.setName(entry.getName().trim());
            attribute.setNameFormat(ATTR_NAME_FORMAT);

            if (entry.isSubmitNull() && (entry.getValue() == null || entry.getValue().isBlank())) {
                AttributeValue attributeValue = OpenSamlUtils.buildSamlObject(AttributeValue.class);
                attributeValue.getUnknownAttributes().put(
                        new QName(XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI, "nil", "xsi"),
                        "true");
                attribute.getAttributeValues().add(attributeValue);
            } else if (entry.getValue() != null) {
                XSStringBuilder stringBuilder = (XSStringBuilder) XMLObjectProviderRegistrySupport
                        .getBuilderFactory().getBuilder(XSString.TYPE_NAME);
                XSString value = stringBuilder.buildObject(
                        AttributeValue.DEFAULT_ELEMENT_NAME, XSString.TYPE_NAME);
                value.setValue(entry.getValue());
                attribute.getAttributeValues().add(value);
            }
            statement.getAttributes().add(attribute);
        }
        return statement;
    }

    private Signature buildSignature(Credential credential) {
        Signature signature = OpenSamlUtils.buildSamlObject(Signature.class);
        signature.setSigningCredential(credential);
        signature.setSignatureAlgorithm(SignatureConstants.ALGO_ID_SIGNATURE_RSA_SHA256);
        signature.setCanonicalizationAlgorithm(SignatureConstants.ALGO_ID_C14N_EXCL_OMIT_COMMENTS);
        return signature;
    }

    private static String trimOrDefault(String value, String defaultValue) {
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        return defaultValue;
    }
}
