package com.shop.user.security;

import com.shop.user.entity.UserEntity;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

/**
 * Service responsible for generating JWT access tokens.
 *
 * <p>
 * Tokens contain the user's email as subject and their role
 * as a claim. Tokens are signed using the HS256 algorithm.
 * </p>
 */
@Service
public class JwtService {

    private final SecretKey signingKey;

    private final long expirationMs;

    /**
     * Initializes the JWT signing key and token expiration.
     *
     * @param secret Base64 encoded signing secret
     * @param expirationMs token validity in milliseconds
     */
    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.expiration-ms}") long expirationMs
    ) {
        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );
        this.expirationMs = expirationMs;
    }

    /**
     * Generates a signed JWT access token for a user.
     *
     * @param user authenticated user
     * @return generated JWT token
     */
    public String generateToken(UserEntity user) {

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMs)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

//    Understand the important methods

//    Method	Purpose
//    subject()	Stores user's email
//    claim()	Stores additional information, here user role
//    issuedAt()	Token creation time
//    expiration()	Token expiry time
//    signWith()	Digitally signs the token
//    compact()	Produces the JWT string
}