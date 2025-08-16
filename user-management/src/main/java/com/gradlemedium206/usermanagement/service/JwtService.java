package com.gradlemedium206.usermanagement.service;

import com.gradlemedium206.usermanagement.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Service for JWT token generation, validation, and management.
 * Handles creation of access tokens and refresh tokens as well as token validation and parsing.
 */
@Service
public class JwtService {

    @Value("${jwt.secret:defaultSecretKey}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}") // Default: 24 hours
    private int jwtExpirationMs;

    @Value("${jwt.refresh.expiration:604800000}") // Default: 7 days
    private int refreshTokenExpirationMs;

    /**
     * Initialize the service and encode the JWT secret key.
     */
    @PostConstruct
    protected void init() {
        jwtSecret = Base64.getEncoder().encodeToString(jwtSecret.getBytes());
    }

    /**
     * Generate a JWT token for a user.
     *
     * @param user The user for whom to generate the token
     * @return The generated JWT token
     */
    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());
        
        // Add user roles as claims if needed
        // TODO: Add role-based claims for authorization purposes

        return createToken(claims, user.getUsername(), jwtExpirationMs);
    }

    /**
     * Generate a refresh token for a user.
     * Refresh tokens have longer expiration time and are used to get new access tokens.
     *
     * @param user The user for whom to generate the refresh token
     * @return The generated refresh token
     */
    public String generateRefreshToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("tokenType", "refresh");
        
        return createToken(claims, user.getUsername(), refreshTokenExpirationMs);
    }

    /**
     * Create a JWT token with the specified claims, subject, and expiration time.
     *
     * @param claims Extra claims to add to the token
     * @param subject The subject of the token (typically the username)
     * @param expirationMs Token expiration time in milliseconds
     * @return The created JWT token
     */
    private String createToken(Map<String, Object> claims, String subject, int expirationMs) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    /**
     * Validate a JWT token.
     *
     * @param token The token to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            return !isTokenExpired(token);
        } catch (JwtException e) {
            // FIXME: Improve exception handling to distinguish between different JWT exceptions
            return false;
        }
    }

    /**
     * Extract the username from a JWT token.
     *
     * @param token The JWT token
     * @return The username extracted from the token
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * Extract the expiration date from a JWT token.
     *
     * @param token The JWT token
     * @return The expiration date extracted from the token
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * Generate a new access token using a refresh token.
     *
     * @param refreshToken The refresh token
     * @return A new access token if the refresh token is valid, null otherwise
     * @throws IllegalArgumentException If the refresh token is invalid or expired
     */
    public String refreshToken(String refreshToken) {
        if (!validateToken(refreshToken)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        Claims claims = getAllClaimsFromToken(refreshToken);
        
        // Verify this is a refresh token
        if (!"refresh".equals(claims.get("tokenType"))) {
            throw new IllegalArgumentException("Token is not a refresh token");
        }
        
        String username = claims.getSubject();
        Long userId = claims.get("userId", Long.class);
        
        // Create new claims for access token
        Map<String, Object> newClaims = new HashMap<>();
        newClaims.put("userId", userId);
        
        // TODO: Load user from database to ensure user still exists and has proper permissions
        
        return createToken(newClaims, username, jwtExpirationMs);
    }

    /**
     * Extract a specific claim from a JWT token.
     *
     * @param token The JWT token
     * @param claimsResolver Function to extract the specific claim
     * @param <T> The type of the claim
     * @return The extracted claim
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from a JWT token.
     *
     * @param token The JWT token
     * @return All claims from the token
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Validate a refresh token.
     *
     * @param refreshToken The refresh token to validate
     * @return true if the refresh token is valid, false otherwise
     */
    public boolean validateRefreshToken(String refreshToken) {
        try {
            Claims claims = getAllClaimsFromToken(refreshToken);
            
            // Verify this is a refresh token
            if (!"refresh".equals(claims.get("tokenType"))) {
                return false;
            }
            
            return !isTokenExpired(refreshToken);
        } catch (JwtException e) {
            return false;
        }
    }
    
    /**
     * Extract username from a JWT token.
     *
     * @param token The token to extract the username from
     * @return The username extracted from the token
     */
    public String extractUsername(String token) {
        return getUsernameFromToken(token);
    }
    
    /**
     * Check if a JWT token is expired.
     *
     * @param token The JWT token
     * @return true if the token is expired, false otherwise
     */
    private boolean isTokenExpired(String token) {
        Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
}