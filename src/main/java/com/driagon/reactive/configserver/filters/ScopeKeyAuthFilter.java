package com.driagon.reactive.configserver.filters;

import com.driagon.reactive.configserver.repositories.IScopeRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.ServerAuthenticationEntryPointFailureHandler;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

public final class ScopeKeyAuthFilter extends AuthenticationWebFilter {

    public ScopeKeyAuthFilter(IScopeRepository repository) {
        super((Authentication token) -> repository.findScopeByName(token.getName())
                .filter(scope -> scope.getAccessSecretKey() != null && MessageDigest.isEqual(
                        scope.getAccessSecretKey().toString().getBytes(StandardCharsets.UTF_8),
                        token.getCredentials().toString().getBytes(StandardCharsets.UTF_8)))
                .<Authentication>map(scope -> UsernamePasswordAuthenticationToken.authenticated(
                        scope.getName(), null, List.of(new SimpleGrantedAuthority("ROLE_SCOPE_KEY_AUTH"))))
                .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid scope credentials"))));

        setServerAuthenticationConverter(ScopeKeyAuthFilter::credentials);
        setAuthenticationFailureHandler(new ServerAuthenticationEntryPointFailureHandler(
                new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED)));
    }

    private static Mono<Authentication> credentials(ServerWebExchange exchange) {
        HttpHeaders headers = exchange.getRequest().getHeaders();
        String name = headers.getFirst("X-Scope-Name");
        String key = headers.getFirst("X-Scope-Access-Key");
        if (name == null && key == null) {
            return Mono.empty();
        }
        if (!StringUtils.hasText(name) || !StringUtils.hasText(key) || headers.containsHeader(HttpHeaders.AUTHORIZATION)) {
            return Mono.error(new BadCredentialsException("Invalid scope credentials"));
        }
        return Mono.just(UsernamePasswordAuthenticationToken.unauthenticated(name, key));
    }
}
