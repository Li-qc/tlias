package com.itheima.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

public class JwtUtils {

    // JWT 签名密钥：优先从环境变量 JWT_SECRET 读取（Base64 编码、长度至少 32 字节）；
    // 未设置时使用下面的演示密钥，仅供本地运行，正式部署必须设置自己的 JWT_SECRET。
    private static final String signKey = resolveSignKey();

    private static String resolveSignKey() {
        String secret = System.getenv("JWT_SECRET");
        return (secret == null || secret.isBlank())
                ? "dGxpYXMtZGVtby1zZWNyZXQta2V5LWNoYW5nZS1tZS0wMTIzNDU2Nzg5"
                : secret;
    }
    private static final Long expire = 43200000L; // 有效期12小时

    /**
     * 生成JWT令牌
     */
    public static String generateJwt(Map<String, Object> claims) {
        return Jwts.builder()
                .addClaims(claims)
                .signWith(SignatureAlgorithm.HS256, signKey)
                .setExpiration(new Date(System.currentTimeMillis() + expire))
                .compact();
    }

    /**
     * 解析JWT令牌
     * @param jwt JWT令牌
     * @return JWT第二部分负载 payload 中存储的内容
     */
    public static Claims parseJWT(String jwt) {
        return Jwts.parserBuilder()
                .setSigningKey(signKey)
                .build()
                .parseClaimsJws(jwt)
                .getBody();
    }
}
