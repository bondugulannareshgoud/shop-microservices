package com.shop.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Configuration for reactive JWT decoding and validation.
 *
 * <p>
 * Configures JWT signature verification using the shared
 * HS256 signing secret used by User Service.
 * </p>
 */
@Configuration
public class JwtConfig {

    /**
     * Creates a reactive JWT decoder.
     *
     * @param secret Base64 encoded JWT signing secret
     * @return configured reactive JWT decoder
     */
    @Bean
    public ReactiveJwtDecoder jwtDecoder(
            @Value("${security.jwt.secret}") String secret
    ) {

        byte[] keyBytes = Base64.getDecoder().decode(secret);

        SecretKey signingKey = new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );

        return NimbusReactiveJwtDecoder.withSecretKey(signingKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Converts the custom role claim in JWT into Spring Security authorities.
     *
     * Example:
     * JWT role = USER  -> ROLE_USER
     * JWT role = ADMIN -> ROLE_ADMIN
     */
    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

//    Why?
//            - JwtDecoder → Synchronous JWT validation.
//            - ReactiveJwtDecoder → Non-blocking JWT validation for reactive applications.
//    Correct
//    Ee parts correct ga unnayi:
//            1. ReactiveJwtDecoder — WebFlux Gateway kosam correct.
//            2. Base64.getDecoder().decode(secret) — shared secret decode chesthundi.
//            3. MacAlgorithm.HS256 — User Service signing algorithm tho match avuthundi.
//            4. setAuthoritiesClaimName("role") — JWT lo custom role claim read chesthundi.
//            5. setAuthorityPrefix("ROLE_") — USER ni ROLE_USER ga convert chesthundi.
//            6. ReactiveJwtAuthenticationConverterAdapter — synchronous converter ni reactive converter ga adapt chesthundi.
}