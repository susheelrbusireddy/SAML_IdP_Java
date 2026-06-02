package com.saml.idp.saml;

import jakarta.annotation.PostConstruct;
import net.shibboleth.shared.component.ComponentInitializationException;
import org.opensaml.core.config.InitializationException;
import org.opensaml.core.config.InitializationService;

/**
 * Initializes the OpenSAML runtime once at application startup.
 */
public class OpenSamlBootstrap {

    @PostConstruct
    public void init() throws InitializationException, ComponentInitializationException {
        InitializationService.initialize();
    }
}
