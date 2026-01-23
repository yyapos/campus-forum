package com.shenkong.util;

import com.mysql.cj.util.StringUtils;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @Author 写你的名字
 * @Date 2025/11/17 下午8:43 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
    @Component
    public class JwtHelper {
        @Value("${config.jwt.secret}")
        private String tokenSignKey;

    /**
     * 创建带端标识的JWT令牌（可指定有效期）
     * @param id 商家ID/合伙人ID
     * @param name 商家名/合伙人名
     * @param clientType 端类型：merchant/partner
     * @param days 有效期(天)
     * @return 生成的令牌字符串（非法端标识抛异常）
     */
    public String createTokenWithClientType(Integer id, String name, String clientType, int days) {
        Set<String> validClientTypes = new HashSet<>(Arrays.asList(
                "merchant",   // 商家端
                "partner",    // 合伙人端
                "admin"   // 后台端
        ));
        // 2. 校验端标识合法性
        if (!validClientTypes.contains(clientType)) {
            throw new IllegalArgumentException("非法端类型：" + clientType + "，仅支持 " + validClientTypes);
        }


        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, days);

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);          // 原有字段：存储ID
        claims.put("clientType", clientType); // 新增：存储端标识

        return Jwts.builder()
                .setClaims(claims)        // 自定义声明（含端标识）
                .setSubject(name)         // 主题（商家/合伙人名）
                .setIssuedAt(new Date())  // 签发时间
                .setExpiration(calendar.getTime())  // 过期时间
                .signWith(getSecretKey(), SignatureAlgorithm.HS256) // 原有签名逻辑
                .compact();
    }

    // 提取端标识的方法（过滤器用）
    public String extractClientType(String token) {
        Claims claims = getAllClaims(token);
        return claims != null ? (String) claims.get("clientType") : null;
    }
        // 获取签名密钥
        public SecretKey getSecretKey() {
            return Keys.hmacShaKeyFor(tokenSignKey.getBytes(StandardCharsets.UTF_8));
        }

        /**
         * 创建JWT令牌，默认7天有效期
         * @param id 用户ID
         * @param name 用户名
         * @return 生成的令牌字符串
         */
        public String createToken(Integer id, String name) {
            return createToken(id, name, 7);
        }

        /**
         * 创建JWT令牌，可指定有效期
         * @param id 用户ID
         * @param name 用户名
         * @param days 有效期(天)
         * @return 生成的令牌字符串
         */
        public String createToken(Integer id, String name, int days) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DATE, days);

            Map<String, Object> claims = new HashMap<>();
            claims.put("id", id);

            return Jwts.builder()
                    .setClaims(claims)        // 自定义声明
                    .setSubject(name)         // 主题（用户名）
                    .setIssuedAt(new Date())  // 签发时间
                    .setExpiration(calendar.getTime())  // 过期时间
                    .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                    .compact();
        }

        /**
         * 验证令牌是否有效
         * @param token JWT令牌
         * @return 有效返回true，否则返回false
         */
        public boolean verify(String token) {
            if (StringUtils.isNullOrEmpty(token)) {
                return false;
            }
            try {

                Jwts.parser()
                        .setSigningKey(getSecretKey())
                        .build()
                        .parseClaimsJws(token);
                return true;
            } catch (SignatureException e) {
                return false;  // 签名错误
            } catch (ExpiredJwtException e) {
                return false;  // 令牌过期
            } catch (MalformedJwtException e) {
                return false;  // 令牌格式错误
            } catch (InvalidClaimException e) {
                return false;  // 声明无效
            } catch (JwtException e) {
                return false;  // 其他JWT异常
            }
        }

        /**
         * 从令牌中获取所有声明（返回Claims类型，保留标准方法）
         */
        public Claims getAllClaims(String token) {
            if (StringUtils.isNullOrEmpty(token)) {
                return null;
            }
            try {
                Jws<Claims> claimsJwts = Jwts.parser()
                        .setSigningKey(getSecretKey())
                        .build()
                        .parseClaimsJws(token);
                return claimsJwts.getBody();
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * 从令牌中获取用户名
         */
        public String extractUsername(String token) {
            Claims claims = getAllClaims(token);
            return claims != null ? claims.getSubject() : null;
        }

        /**
         * 从令牌中获取用户ID
         */
        public Integer extractUserId(String token) {
            Claims claims = getAllClaims(token);
            return claims != null ? (Integer) claims.get("id") : null;
        }

        /**
         * 获取令牌的签发时间
         * @param token JWT令牌
         * @return 签发时间，失败返回null
         */
        public Date extractIssuedAt(String token) {
            Claims claims = getAllClaims(token);
            return claims != null ? claims.getIssuedAt() : null;
        }

        /**
         * 获取令牌的过期时间
         * @param token JWT令牌
         * @return 过期时间，失败返回null
         */
        public Date extractExpiration(String token) {
            Claims claims = getAllClaims(token);
            return claims != null ? (Date) claims.getExpiration() : null;
        }
        /**
         * 检查令牌是否已过期
         * @param token JWT令牌
         * @return 已过期返回true，否则返回false
         */
        public boolean isTokenExpired(String token){
            Date expiration= extractExpiration(token);
            return expiration !=null && expiration.before(new Date());
        }
        /**
         * 刷新令牌（生成新的令牌，保持相同的用户信息）
         * @param token 旧令牌
         * @return 新令牌，失败返回null
         */
        public String refreshToken(String token){
            if(!verify(token)){
                return null;
            }
            Claims claims = getAllClaims(token);
            if(claims ==null){
                return null;
            }
            Integer id = (Integer) claims.get("id");
            String username = claims.getSubject().toString();
            return createToken(id, username);
        }
    }

