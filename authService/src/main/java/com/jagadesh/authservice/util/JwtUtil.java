package com.jagadesh.authservice.util;

import com.jagadesh.authservice.model.AuthUserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${spring.jwt.secret}")
    private String secret;
    private SecretKey secretKey;
    private final Long expiration = 1000*60*20L; //20 minutes

    @PostConstruct
    public void init() {
        secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(String userId, String username, AuthUserRole role) {
        return Jwts.builder()
                .setSubject(userId)
                .claim("username", username)
                .claim("role", role.name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+ expiration))
                .signWith(secretKey)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    public AuthUserRole extractUserRole(String token) {
        String role = (String) extractClaims(token).get("role");
        return AuthUserRole.valueOf(role);
    }

    public boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    public boolean validateToken(String token, String username, UserDetails userDetails){
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    public Long getExpiration(String token) {
        return extractClaims(token).getExpiration().getTime();
    }
}
