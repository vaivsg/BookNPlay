package com.booknplay.gateway.security;

import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Component
public class JwtReactiveAuthenticationManager implements org.springframework.security.authentication.ReactiveAuthenticationManager {

    private final JwtTokenValidator jwtTokenValidator;
    private final ServerHttpBearerAuthenticationConverter authenticationConverter;

    public JwtReactiveAuthenticationManager(JwtTokenValidator jwtTokenValidator,
                                            ServerHttpBearerAuthenticationConverter authenticationConverter) {
        this.jwtTokenValidator = jwtTokenValidator;
        this.authenticationConverter = authenticationConverter;
    }

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        String token = authentication.getCredentials().toString();
        try {
            Claims claims = jwtTokenValidator.parse(token);
            String email = claims.get("email", String.class);
            String role = claims.get("role", String.class);
            if (email == null || role == null) {
                return Mono.empty();
            }
            User principal = new User(email, token,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)));
            AbstractAuthenticationToken auth = new UsernamePasswordAuthenticationToken(principal, token, principal.getAuthorities());
            return Mono.just(auth);
        } catch (Exception ex) {
            return Mono.empty();
        }
    }

    public AuthenticationWebFilter authenticationWebFilter() {
        AuthenticationWebFilter filter = new AuthenticationWebFilter(this);
        filter.setServerAuthenticationConverter(authenticationConverter);
        return filter;
    }
}

