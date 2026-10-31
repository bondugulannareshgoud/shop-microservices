package com.shop.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Configures security rules for the API Gateway.
 *
 * <p>Public endpoints are accessible without authentication.
 * All other endpoints require a valid JWT token.</p>
 *
 * @Configuration Marks this as a configuration class
 * @Bean Registers security filter chain
 * SecurityWebFilterChain	Defines reactive security rules
 * csrf().disable()	Disables CSRF protection for our stateless API
 * permitAll()	Allows requests without authentication
 * authenticated()	Requires authentication
 * oauth2ResourceServer()	Enables JWT-based authentication
 */
@Configuration
public class SecurityConfig {

    private final Converter<Jwt, Mono<AbstractAuthenticationToken>>
            jwtAuthenticationConverter;

    public SecurityConfig(Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter) {
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
    }

    /**
     * Configures reactive security and JWT authentication.
     *
     * @param http reactive HTTP security configuration
     * @return configured security filter chain
     */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange

                        .pathMatchers(HttpMethod.POST, "/api/users")
                        .permitAll()
                        .pathMatchers(HttpMethod.POST, "/api/users/login")
                        .permitAll()

                        // Product read access
                        .pathMatchers(HttpMethod.GET,
                                "/api/products",
                                "/api/products/**")
                        .hasAnyRole("USER", "ADMIN")

                        // Product write access - ADMIN only
                        .pathMatchers(HttpMethod.POST,
                                "/api/products",
                                "/api/products/**")
                        .hasRole("ADMIN")

                        .pathMatchers(HttpMethod.PUT,
                                "/api/products",
                                "/api/products/**")
                        .hasRole("ADMIN")

                        .pathMatchers(HttpMethod.DELETE,
                                "/api/products",
                                "/api/products/**")
                        .hasRole("ADMIN")

                        .pathMatchers(HttpMethod.PATCH,
                                "/api/products",
                                "/api/products/**")
                        .hasRole("ADMIN")

                        // All remaining endpoints require authentication
                        .anyExchange()
                        .authenticated()
                )

                // Enable JWT validation
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)
                        )
                )
                .build();
    }


}