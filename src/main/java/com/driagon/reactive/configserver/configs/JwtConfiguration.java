package com.driagon.reactive.configserver.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.util.Assert;
import reactor.core.publisher.Flux;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Collection;

@Configuration(proxyBeanMethods = false)
public class JwtConfiguration {

    // With issuer-uri alone, Spring Boot supplies the reactive decoder and validates the issuer.
    @Bean
    @ConditionalOnProperty(name = "jwt.secret")
    ReactiveJwtDecoder sharedSecretDecoder(@Value("${jwt.secret}") String secret,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}") String issuer) {
        Assert.isTrue(issuer.isBlank(), "Configure either jwt.secret or the JWT issuer URI");
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        Assert.isTrue(!secret.isBlank() && key.length >= 32, "JWT_SECRET must contain at least 32 bytes");
        return NimbusReactiveJwtDecoder.withSecretKey(new SecretKeySpec(key, "HmacSHA256")).build();
    }

    @Bean
    ReactiveJwtAuthenticationConverter jwtAuthenticationConverter() {
        var converter = new ReactiveJwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            // Only a verified scope key may grant ROLE_SCOPE_KEY_AUTH.
            if (!(jwt.getClaim("roles") instanceof Collection<?> roles)) {
                return Flux.empty();
            }
            return Flux.fromIterable(roles)
                    .filter(role -> "USER".equals(role) || "ADMIN".equals(role))
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role));
        });
        return converter;
    }
}
