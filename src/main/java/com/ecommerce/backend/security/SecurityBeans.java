// backend/src/main/java/com/ecommerce/backend/security/SecurityBeans.java
package com.ecommerce.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

@Configuration
public class SecurityBeans {

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        // Toma el AuthenticationManager construido por Spring en base al AuthenticationProvider registrado
        return authConfig.getAuthenticationManager();
    }
}
