package com.saml.idp.saml;

import net.shibboleth.shared.primitive.NonnullSupplier;
import org.opensaml.core.xml.XMLObject;
import org.opensaml.core.xml.XMLObjectBuilder;
import org.opensaml.core.xml.config.XMLObjectProviderRegistrySupport;
import org.opensaml.core.xml.io.MarshallingException;
import org.opensaml.core.xml.io.Unmarshaller;
import org.opensaml.core.xml.io.UnmarshallingException;
import org.w3c.dom.Element;

import javax.xml.namespace.QName;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.UUID;

public final class OpenSamlUtils {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private OpenSamlUtils() {
    }

    public static <T> T buildSamlObject(Class<T> clazz) {
        try {
            QName elementName = (QName) clazz.getField("DEFAULT_ELEMENT_NAME").get(null);
            XMLObjectBuilder<?> builder = XMLObjectProviderRegistrySupport.getBuilderFactory()
                    .getBuilder(elementName);
            if (builder == null) {
                throw new IllegalStateException("No builder for " + elementName);
            }
            @SuppressWarnings("unchecked")
            T object = (T) builder.buildObject(elementName);
            return object;
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Cannot build SAML object: " + clazz.getSimpleName(), e);
        }
    }

    public static String generateId() {
        return "_" + UUID.randomUUID().toString().replace("-", "");
    }

    public static byte[] generateRandomBytes(int size) {
        byte[] bytes = new byte[size];
        SECURE_RANDOM.nextBytes(bytes);
        return bytes;
    }

    public static XMLObject unmarshallFromXml(String xml) throws UnmarshallingException {
        try {
            var parserPool = XMLObjectProviderRegistrySupport.getParserPool();
            var document = parserPool.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
            Element element = document.getDocumentElement();
            Unmarshaller unmarshaller = XMLObjectProviderRegistrySupport.getUnmarshallerFactory()
                    .getUnmarshaller(element);
            if (unmarshaller == null) {
                throw new UnmarshallingException("No unmarshaller for root element");
            }
            return unmarshaller.unmarshall(element);
        } catch (net.shibboleth.shared.xml.XMLParserException e) {
            throw new UnmarshallingException("Failed to parse SAML XML", e);
        }
    }

    public static String marshallToString(XMLObject object) throws MarshallingException {
        var marshaller = XMLObjectProviderRegistrySupport.getMarshallerFactory().getMarshaller(object);
        if (marshaller == null) {
            throw new MarshallingException("No marshaller for " + object.getElementQName());
        }
        var element = marshaller.marshall(object);
        return net.shibboleth.shared.xml.SerializeSupport.nodeToString(element);
    }

    public static NonnullSupplier<byte[]> secureRandomIdSupplier() {
        return () -> generateRandomBytes(16);
    }
}
