package com.electronic.store.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtHelper {

    // A secure signing key is crucial. Generate and store this securely.
    // The key below is for demonstration and must be at least 256 bits for HS256.
	
    //requirement :
    public static final long JWT_TOKEN_VALIDITY = 5 * 60 * 60;
	
    private SecretKey key;

    public JwtHelper(@Value("${jwt.secret}") String secretString) {
        // Use a secure key generation method, this decodes a Base64 encoded string
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretString));
    }
    


    // --- Token Creation ---

    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                // Set expiration time (e.g., 1 hour)
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                // Sign the token with the key
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    // --- Token Parsing and Validation ---

    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpirationDate(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        // Use Jwts.parser() to get a builder, configure it, and call build()
        // The verifyWith(key) method is the modern equivalent of setSigningKey(key)
        return Jwts.parser()
                .verifyWith(key) // Verifies the signature
                .build() // Builds the immutable parser instance
                .parseSignedClaims(token) // Parses the token as signed claims
                .getPayload(); // Retrieves the claims body
    }

    private Boolean isTokenExpired(String token) {
        return extractExpirationDate(token).before(new Date());
    }
}

/* JWTHelper class is responsible for creating, parsing, and validating JWT tokens.
 * This class uses the jjwt(dependency) library to handle JWT operations.
 * This class includes methods to generate tokens, extract claims(specific piece of information from a JWT token like expiration etc)
 * , and validate tokens.
 * 
 * 
 * */
