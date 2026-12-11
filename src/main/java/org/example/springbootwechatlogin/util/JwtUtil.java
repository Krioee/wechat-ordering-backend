package org.example.springbootwechatlogin.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT（JSON Web Token）工具类，提供令牌生成、解析、验证等功能
 *
 * <p>用于实现基于JWT的无状态用户认证机制，支持生成包含用户标识信息的令牌，
 * 并提供令牌解析和有效性校验能力，适用于前后端分离架构中的身份验证场景。</p>
 *
 * @author SpringBootWechatLogin
 * @version 1.0.1
 * @since 2024-01-01
 */
@Component
public class JwtUtil {

    /**
     * JWT签名密钥，从配置文件中读取
     */
    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * 令牌过期时间，默认7天（单位：毫秒）
     */
    private static final long EXPIRATION_TIME = 7 * 24 * 60 * 60 * 1000L;

    /**
     * 生成包含用户ID和openid的JWT令牌
     *
     * @param userId 用户的唯一标识ID
     * @param openid 微信用户的唯一标识openid
     * @return 生成的JWT令牌字符串
     * @throws IllegalArgumentException 如果userId为null或openid为空字符串
     */
    public String generateToken(Long userId, String openid) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (openid == null || openid.trim().isEmpty()) {
            throw new IllegalArgumentException("openid不能为空");
        }

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);

        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .claim("waiter_id", userId)              // 核心修改：自定义字段名 "waiter_id"，值为 userId
                .claim("openid", openid)              // 添加openid声明
                .setIssuedAt(now)                      // 设置签发时间
                .setExpiration(expiryDate)             // 设置过期时间
                .signWith(key, SignatureAlgorithm.HS256) // 使用HS256算法签名
                .compact();                            // 生成最终的JWT字符串
    }




    /**
     * 从JWT令牌中提取用户ID
     *
     * @param token JWT令牌字符串
     * @return 解析出的用户ID
     * @throws Exception 当令牌为空、无效、过期或不包含有效用户ID时抛出异常
     */
    public Long extractwaiter_id(String token) throws Exception {
        if (token == null || token.trim().isEmpty()) {
            throw new Exception("JWT令牌不能为空");
        }

        try {
            SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            //从 JWT中的"waiter_id" 字段提取值
            Long waiterId = claims.get("waiter_id", Long.class);
            if (waiterId == null) {
                throw new Exception("JWT令牌中不包含有效的waiter_id");
            }

            return waiterId; // 直接返回 Long 类型，无需再转字符串
        } catch (Exception e) {
            throw new Exception("无效或过期的JWT令牌: " + e.getMessage(), e);
        }
    }

    /**
     * 从JWT令牌中提取openid
     *
     * @param token JWT令牌字符串
     * @return 解析出的openid
     * @throws Exception 当令牌为空、无效、过期或不包含有效openid时抛出异常
     */
    public String getOpenidFromToken(String token) throws Exception {
        if (token == null || token.trim().isEmpty()) {
            throw new Exception("JWT令牌不能为空");
        }

        try {
            SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String openid = claims.get("openid", String.class);
            if (openid == null || openid.trim().isEmpty()) {
                throw new Exception("JWT令牌中不包含有效的openid");
            }
            return openid;
        } catch (Exception e) {
            throw new Exception("无效或过期的JWT令牌: " + e.getMessage(), e);
        }
    }

    /**
     * 验证JWT令牌的有效性
     *
     * @param token JWT令牌字符串
     * @return 若令牌有效则返回true，否则返回false
     */
    public boolean validateToken(String token) {
        try {
            extractUserId(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void extractUserId(String token) {

    }
}