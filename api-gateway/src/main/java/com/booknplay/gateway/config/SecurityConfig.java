package com.booknplay.gateway.config;

import com.booknplay.gateway.security.JwtReactiveAuthenticationManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

@Configuration
@EnableReactiveMethodSecurity
public class SecurityConfig {

    private final JwtReactiveAuthenticationManager authenticationManager;
    private final CorsConfigurationSource corsConfigurationSource;

    public SecurityConfig(JwtReactiveAuthenticationManager authenticationManager,
                          CorsConfigurationSource corsConfigurationSource) {
        this.authenticationManager = authenticationManager;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .authenticationManager(authenticationManager)
                .addFilterBefore(authenticationManager.authenticationWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/register").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/v1/turfs/admin/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/v1/turfs/admin/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.POST, "/api/v1/turfs", "/api/v1/turfs/*/slots").hasAnyRole("OWNER", "ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/api/v1/turfs/**").hasAnyRole("OWNER", "ADMIN")
                        .pathMatchers(HttpMethod.POST, "/api/v1/turfs/**").hasAnyRole("OWNER", "ADMIN")
                        .pathMatchers(HttpMethod.POST, "/api/v1/bookings/create").hasAnyRole("USER", "OWNER", "ADMIN")
                        .pathMatchers(HttpMethod.GET, "/api/v1/bookings/past").hasAnyRole("USER", "OWNER", "ADMIN")
                        .pathMatchers(HttpMethod.GET, "/api/v1/bookings/search").hasAnyRole("USER", "OWNER", "ADMIN")
                        .anyExchange().authenticated())
                .build();
    }
}

