package com.edu.b_f_m_share.util;

import com.edu.b_f_m_share.constant.JwtConstant;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class JwtUtil {

    // 使用固定密钥，避免每次重启应用都生成新密钥导致旧 token 失效
    private static final Key key;
    
    static {
        // 使用固定的密钥字符串生成 Key
        byte[] keyBytes = JwtConstant.SECRET.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        // 确保密钥至少有 64 字节（512 位）用于 HS512 算法
        if (keyBytes.length < 64) {
            // 如果密钥太短，使用 SHA-512 哈希来生成足够长的密钥
            try {
                java.security.MessageDigest sha = java.security.MessageDigest.getInstance("SHA-512");
                keyBytes = sha.digest(keyBytes);
            } catch (java.security.NoSuchAlgorithmException e) {
                log.error("生成密钥失败", e);
            }
        }
        key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成JWT令牌
     */
    public static String generateToken(Long userId, String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JwtConstant.EXPIRATION);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(userId))
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key)  // 使用Key对象签名
                .compact();
    }

    /**
     * 从token中解析用户ID
     */
    public static Long parseUserId(String token) {
        try {
            Claims claims = parseToken(token);
            if (claims.get("userId") != null) {
                return Long.parseLong(claims.get("userId").toString());
            }
            return Long.parseLong(claims.getSubject());
        } catch (Exception e) {
            log.error("解析用户ID失败: {}", e.getMessage());
            throw new RuntimeException("无效的token");
        }
    }

    /**
     * 安全地从token中解析用户ID，失败时返回null
     */
    public static Long parseUserIdSafely(String token) {
        try {
            return parseUserId(token);
        } catch (Exception e) {
            log.warn("安全解析用户ID失败，返回null: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从token中获取用户ID（别名方法）
     */
    public static Long getUserIdFromToken(String token) {
        return parseUserId(token);
    }

    /**
     * 从token中获取用户邮箱
     */
    public static String getEmailFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.get("email", String.class);
        } catch (Exception e) {
            log.error("解析用户邮箱失败: {}", e.getMessage());
            throw new RuntimeException("无效的token");
        }
    }

    /**
     * 解析token - 使用新版API
     */
    private static Claims parseToken(String token) {
        if (token != null && token.startsWith(JwtConstant.TOKEN_PREFIX)) {
            token = token.substring(JwtConstant.TOKEN_PREFIX.length());
        }

        return Jwts.parserBuilder()
                .setSigningKey(key)  // 使用Key对象
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 验证token是否有效
     */
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取当前使用的密钥（用于调试）
     */
    public static Key getSigningKey() {
        return key;
    }
}