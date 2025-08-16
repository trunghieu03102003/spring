package vn.tayjava.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import vn.tayjava.common.TokenType;
import vn.tayjava.exception.InvalidDataException;
import vn.tayjava.service.JwtService;

import java.nio.file.AccessDeniedException;
import java.security.Key;
import io.jsonwebtoken.SignatureException;
import java.util.*;
import java.util.function.Function;

@Service
@Slf4j(topic = "JWT-SERVICE")
public class JwtServiceImpl implements JwtService {
    @Value("${jwt.expiryminustes}")
    private long expiryminustes;
    @Value("${jwt.expirDay}")
    private long expirDay;
    @Value("${jwt.accessKey}")
    private String accessKey;
    @Value("${jwt.refreshKey}")
    private String refreshKey;
    @Override
    public String generateAccessToken(long userId, String username, Collection<? extends GrantedAuthority> authorities) {
        log.info("Generating access token for user {} with authorities {}", userId, authorities);
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role",authorities);
        return generateToken(claims,username);
    }

    @Override
    public String generateRefreshToken(long userId, String username, Collection<? extends GrantedAuthority> authorities) {
        log.info("Generating refresh token for user {} with authorities {}", userId, authorities);
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role",authorities);
        return generateRefreshToken(claims,username);
    }

    @Override
    public String extractUsername(String token, TokenType type) throws AccessDeniedException {
        log.info("Extracting username from token {}", token);
        return extractClaims(type,token,Claims::getSubject);
    }
    private <T> T extractClaims(TokenType type,String token, Function<Claims, T> claimsExtractor) throws AccessDeniedException {
        final Claims claims  = extraAllClaim(token,type);
        return claimsExtractor.apply(claims);
    }

    private Claims extraAllClaim(String token, TokenType type) throws AccessDeniedException {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getKey(type)) // key tương ứng với token type
                    .build()
                    .parseClaimsJws(token)       // parse token đúng chuẩn HS256
                    .getBody();
        } catch (Exception e) {
            throw new AccessDeniedException("Access denied! " + e.getMessage());
        }
    }



    private String generateToken(Map<String,Object> claims, String username) {
    log.info("Generating access token for user {} with claims {}", username, claims);
    return Jwts.builder()
            .setClaims(claims)
            .setSubject(username)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * expiryminustes))
            .signWith(getKey(TokenType.ACCESS_TOKEN), SignatureAlgorithm.HS256)
            .compact();
    }
    private String generateRefreshToken(Map<String,Object> claims, String username) {
        log.info("Generating access token for user {} with claims {}", username, claims);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 *24 * expirDay))
                .signWith(getKey(TokenType.REFRESH_TOKEN), SignatureAlgorithm.HS256)
                .compact();
    }
    private Key getKey(TokenType tokenType) {
        byte[] keyBytes;
        switch (tokenType) {
            case ACCESS_TOKEN -> {
                // Nếu key là Base64 encoded
                keyBytes = Decoders.BASE64.decode(accessKey);
                // Hoặc nếu key là raw string (không khuyến nghị)
                // keyBytes = accessKey.getBytes(StandardCharsets.UTF_8);
            }
            case REFRESH_TOKEN -> {
                keyBytes = Decoders.BASE64.decode(refreshKey);
            }
            default -> throw new InvalidDataException("Invalid token type " + tokenType);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

}
