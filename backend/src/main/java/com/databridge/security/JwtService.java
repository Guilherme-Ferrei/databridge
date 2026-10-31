package com.databridge.security;

import com.databridge.config.DataBridgeProperties;
import com.databridge.domain.UserAccount;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final DataBridgeProperties properties;
    private final SecretKey key;
    public JwtService(DataBridgeProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.jwtSecret().getBytes(StandardCharsets.UTF_8));
    }
    public String issue(UserAccount user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.getId().toString()).claim("email", user.getEmail()).claim("role", user.getRole().name())
                .issuedAt(Date.from(now)).expiration(Date.from(now.plus(Duration.ofMinutes(properties.jwtExpirationMinutes())))).signWith(key).compact();
    }
    public PrincipalUser parse(String token) {
        var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new PrincipalUser(java.util.UUID.fromString(claims.getSubject()), claims.get("email", String.class), UserAccount.Role.valueOf(claims.get("role", String.class)));
    }
}

