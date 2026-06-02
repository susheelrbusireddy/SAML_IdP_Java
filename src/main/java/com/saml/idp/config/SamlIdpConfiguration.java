package com.saml.idp.config;

import com.saml.idp.saml.OpenSamlBootstrap;
import com.saml.idp.saml.SigningCredentialService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SamlIdpProperties.class)
public class SamlIdpConfiguration {

    @Bean
    OpenSamlBootstrap openSamlBootstrap() {
        return new OpenSamlBootstrap();
    }

    @Bean
    SigningCredentialService signingCredentialService(SamlIdpProperties properties) {
        return new SigningCredentialService(properties);
    }
}
