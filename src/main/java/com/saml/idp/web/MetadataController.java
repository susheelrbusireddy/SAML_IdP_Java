package com.saml.idp.web;

import com.saml.idp.saml.IdpMetadataFactory;
import org.opensaml.core.xml.io.MarshallingException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves the IdP SAML 2.0 metadata document at GET /metadata.
 *
 * The response content-type is application/samlmetadata+xml (RFC 7522).
 * Most SPs also accept text/xml or application/xml — a browser will render
 * the raw XML when you open the URL manually.
 */
@RestController
public class MetadataController {

    private static final MediaType SAML_METADATA_TYPE =
            MediaType.parseMediaType("application/samlmetadata+xml");

    private final IdpMetadataFactory metadataFactory;

    public MetadataController(IdpMetadataFactory metadataFactory) {
        this.metadataFactory = metadataFactory;
    }

    @GetMapping(value = "/metadata",
            produces = {"application/samlmetadata+xml", "application/xml", "text/xml"})
    public ResponseEntity<String> metadata() throws MarshallingException {
        String xml = metadataFactory.buildMetadataXml();
        return ResponseEntity.ok()
                .contentType(SAML_METADATA_TYPE)
                .body(xml);
    }
}
