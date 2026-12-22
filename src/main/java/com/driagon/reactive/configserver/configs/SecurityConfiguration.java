package com.driagon.reactive.configserver.configs;

import com.driagon.reactive.configserver.filters.ScopeKeyAuthFilter;
import com.driagon.reactive.configserver.repositories.IScopeRepository;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;

@Configuration(proxyBeanMethods = false)
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class SecurityConfiguration {

    private static final String DRIVER_PROPERTIES = "/api/driver/properties";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityWebFilterChain filterChain(ServerHttpSecurity http, CorsConfigurationSource cors,
            IScopeRepository scopes, Optional<ReactiveJwtDecoder> decoder,
            ReactiveJwtAuthenticationConverter jwtConverter) {
        var scopeKeys = new ScopeKeyAuthFilter(scopes);
        scopeKeys.setRequiresAuthenticationMatcher(
                ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, DRIVER_PROPERTIES));

        return http
                .cors(config -> config.configurationSource(cors))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)
                .requestCache(ServerHttpSecurity.RequestCacheSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(scopeKeys, SecurityWebFiltersOrder.AUTHENTICATION)
                .oauth2ResourceServer(resource -> resource.jwt(jwt -> jwt
                        .jwtDecoder(requireUserToken(decoder))
                        .jwtAuthenticationConverter(jwtConverter)))
                .authorizeExchange(auth -> auth
                        .pathMatchers("/api/auth/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/actuator/**", "/swagger-ui.html", "/swagger-ui/**", "/webjars/swagger-ui/**", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/users/**", "/api/roles/**").permitAll()
                        .pathMatchers(HttpMethod.POST, DRIVER_PROPERTIES).hasRole("SCOPE_KEY_AUTH")
                        .pathMatchers(HttpMethod.GET, "/api/scopes/*/access-key").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.GET, "/api/users/**", "/api/scopes/**", "/api/properties/**", "/api/ui/**").hasAnyRole("ADMIN", "USER")
                        .pathMatchers(HttpMethod.GET, "/api/v1/scopes/**").permitAll()//.hasAnyRole("ADMIN", "USER")
                        .pathMatchers(HttpMethod.POST,"/api/v1/scopes").permitAll()//.hasAnyRole("ADMIN", "USER")
                        .pathMatchers(HttpMethod.POST, "/api/properties/**", "/api/ui/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/api/v1/scopes/**", "/api/ui/**").permitAll()//.hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/api/users/**", "/api/scopes/**", "/api/properties/**", "/api/ui/**", "/api/driver/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/api/users/**", "/api/properties/**", "/api/ui/**", "/api/driver/**").hasRole("ADMIN")
                        .anyExchange().denyAll())
                .build();
    }

    private static ReactiveJwtDecoder requireUserToken(Optional<ReactiveJwtDecoder> decoder) {
        return decoder.<ReactiveJwtDecoder>map(reactiveJwtDecoder -> token -> reactiveJwtDecoder.decode(token)
                .filter(jwt -> StringUtils.hasText(jwt.getSubject()) && jwt.getExpiresAt() != null)
                .switchIfEmpty(Mono.error(new BadJwtException("Missing subject or expiration")))).orElseGet(() -> token -> Mono.error(new BadJwtException("JWT verification is not configured")));
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200", "http://localhost:61483", "http://localhost:59574"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
