package com.gal.afiliaciones.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:configKeycloakTmp.properties")
public class KeycloakConfig {
}
