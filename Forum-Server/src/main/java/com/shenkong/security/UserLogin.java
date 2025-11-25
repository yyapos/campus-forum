//package com.shenkong.security;
//
//import com.shenkong.pojo.User;
//import lombok.Data;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//
//import java.util.ArrayList;
//import java.util.Collection;
//import java.util.List;
//
///**
// * @Author: shenkong_wang
// * @Description: TODO
// * @Date: 2025/11/7  19:48
// * @Version: 1.0
// */
//@Data
//public class UserLogin implements UserDetails {
//
//    private User user;
//    /**
//     * 从数据库查询成功后设置用户权限
//     * @return
//     */
//    @Override
//    public Collection<? extends GrantedAuthority> getAuthorities() {
//        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
//        authorities.add(new SimpleGrantedAuthority(user.getRoles()));
//        return authorities;
//        //也可以这么写
//        //return List.of(new SimpleGrantedAuthority("ADMIN"));
//    }
//
//    /**
//     * 从数据库查询后设置密码
//     * @return
//     */
//    @Override
//    public String getPassword() {
//        return this.user.getUserPwd();
//    }
//    /**
//     * 从数据库查询后设置用户名
//     * @return
//     */
//
//    @Override
//    public String getUsername() {
//        return this.user.getUserName();
//    }
//}
