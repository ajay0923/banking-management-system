package com.bank.security;

import com.bank.config.JwtConfig;
import com.bank.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private final JwtConfig jwtConfig;
    private final RsaKeyProvider rsaKeyProvider;

    public JwtUtil(JwtConfig jwtConfig, RsaKeyProvider rsaKeyProvider) {
        this.jwtConfig = jwtConfig;
        this.rsaKeyProvider = rsaKeyProvider;
    }

    /**
     * Creates a signed JWT containing the caller identity plus role and branch claims.
     */
    public String generateToken(UserDetails userDetails, Long userId, Role role, Long branchId) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + jwtConfig.getExpirationMs());
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("userId", userId)
                .claim("role", role.name())
                .claim("branch_id", branchId)
                .issuedAt(now)
                .expiration(expiresAt)
                .signWith(rsaKeyProvider.getPrivateKey(), Jwts.SIG.RS256)
                .compact();
    }

    /**
     * Reads the subject username from a signed token after signature verification.
     */
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Confirms that the token belongs to the expected user and has not expired yet.
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(rsaKeyProvider.getPublicKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
