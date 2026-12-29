package com.example.tsu260428_rikkei_ojt.security;



import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

// Công cụ tạo mới, giải mã và kiểm tra tính hợp lệ của chuỗi JWT token
@Slf4j
@Component
public class JwtProvider {
    private final SecretKey secretKey;
    private final long expirationMs;

    // Khởi tạo khóa ký HMAC-SHA và thời gian sống của token từ cấu hình application.properties
    public JwtProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs){
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    // Tạo chuỗi JWT token mới chứa username, userId, danh sách quyền và thời hạn
    public String generateToken(UserDetailsImpl userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime()+expirationMs);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("userId",userDetails.getUserId())
                .claim("roles",roles)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    // Giải mã token để lấy lại username của chủ vé
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    // Lấy thời điểm cấp token (iat) để đối chiếu khi người dùng đổi mật khẩu
    public Instant getIssuedAt(String token){
        return Jwts.parser().verifyWith(secretKey).build()
                .parseSignedClaims(token).getPayload()
                .getIssuedAt().toInstant();
    }

    // Kiểm tra chữ ký token có hợp lệ và còn thời hạn sử dụng hay không
    public boolean validateToken(String token) {
        try{
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex){
            log.warn("JWT Token is invalid: {}",ex.getMessage());
            return false;
        }
    }
}
