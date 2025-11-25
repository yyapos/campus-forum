package com.shenkong.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtConfiguration {

    @Value("${config.jwt.secret}")
    private String secret;
    @Value("${config.jwt.expire}")
    private int expire;
    @Value("${config.jwt.header}")
    private String header;
//    public String createToken(User user){
//        Calendar calendar = Calendar.getInstance();
//        calendar.add(Calendar.SECOND, expire);
//        SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
////        Calendar calendar2 = Calendar.getInstance();
////        calendar2.add(Calendar.SECOND, 10);
//        //没写过期时间？？？？？？？？？？？？
//        Map<String,Object> params = new HashMap<>();
//        params.put("userInfo",user);
//        return Jwts.builder()
//                .claims(params)
//                //.expiration(calendar.getTime())
//                .signWith(SignatureAlgorithm.HS256, secretKey)
////                .notBefore(calendar2.getTime())
//                .compact();
//    }
    //token能不能取到值
    public Claims getClaims(String token){
        SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getBody();
    }

//    public String getSubject(String token){
//        return getClaims(token).getSubject();
//    }


}
