package ssu.bench.backend.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ssu.bench.backend.config.properties.SecurityProperties;
import ssu.bench.backend.enums.RoleEnum;
import ssu.bench.backend.models.User;

import java.security.KeyPair;
import java.time.Duration;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final SecurityProperties properties;
    private final KeyPair keyPair;

    public String getUsername(String token) {
        return getClaims(token).getSubject();
    }

    public boolean isExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    public String generateAccessToken(User user) {
        return generateToken(user, properties.accessExpirationTime());
    }

    public String generateRefreshToken(User user) {
        return generateToken(user, properties.refreshExpirationTime());
    }

    private String generateToken(User user, Duration expirationTime) {
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime.toMillis()))
                .claim("roles", user.getRoles().stream().map(RoleEnum::name).toList())
                .signWith(keyPair.getPrivate())
                .compact();
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(keyPair.getPublic())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
