package com.itheima;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


public class JwtTest {

    // HS256 要求密钥 >= 256 bit（32 字节），密钥必须足够长
    SecretKey key = Keys.hmacShaKeyFor(
            "itheima-tlias-secret-key-0123456789abcdef".getBytes(StandardCharsets.UTF_8));

    /**
     * 生成JWT令牌 - Jwts.builder()
     */
    @Test
    public void testGenerateJwt(){
        Map<String,Object> dataMap = new HashMap<>();
        dataMap.put("id",1);
        dataMap.put("username","admin");



        String jwt = Jwts.builder()
                .signWith(SignatureAlgorithm.HS256,key)
                .addClaims(dataMap)
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))// 设置令牌有效期
                .compact();//生成令牌
        System.out.println(jwt);
    }

    /**
     * 解析JWT令牌 - Jwts.parser()
     */
    @Test
    public void testParseJwt(){
        String token =  "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiJhZG1pbiIsImV4cCI6MTc5NDU2Nzg2Nn0.DXOSyl8Vv5IIMIFcJX4znZIBSNMLIRAVQ0og3O0VBtU";

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)//指定密钥
                .build()
                .parseClaimsJws(token)//解析【带签名】的令牌
                .getBody();//获取自定义信息
        System.out.println(claims);
    }
}
