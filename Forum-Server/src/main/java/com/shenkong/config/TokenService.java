//package com.shenkong.config;
//
//import com.shenkong.pojo.User;
//import io.jsonwebtoken.Claims;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.util.Map;
//
//@Component
//public class TokenService {
//    @Autowired
//    private JwtConfiguration jwtConfiguration;
//    public String createToken(User user){
//        String token = this.jwtConfiguration.createToken(user);
//        return token;
//    }
//    public boolean isExpirationDate(String token){
//        try{
//            this.jwtConfiguration.getClaims(token);
//            return true;
//        }catch(Exception e){
//            return false;
//        }
//    }
//
//    public Integer getUserId(String token){
//        return getUserInfo(token).getUserId();
//
//    }
//    public User getUserInfo(String token){
//        Claims claims = this.jwtConfiguration.getClaims(token);
//        Map<String,Object> res = (Map<String, Object>) claims.get("userInfo");
//        User user = new User();
//        user.setUserId(Integer.parseInt(res.get("userId").toString()));
//        user.setUserPwd(res.get("userPwd").toString());
//        user.setUserName(res.get("userName").toString());
//        user.setRoles(res.get("roles").toString());
//        return user;
//    }
//}
//
