//package com.shenkong.security;
//
//import com.shenkong.pojo.User;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.stereotype.Service;
//
///**
// * @Author: shenkong_wang
// * @Description: TODO
// * @Date: 2025/11/7  19:47
// * @Version: 1.0
// */
//@Service
//public class UserDetailServiceImpl implements UserDetailsService {
//
//    @Autowired
//    private BCryptPasswordEncoder bCryptPasswordEncoder;
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        User user = new User();
//        user.setUserName("admin");
//        user.setUserPwd(bCryptPasswordEncoder.encode("admin"));
//        user.setUserId(1);
//        user.setRoles("ROLE_ADMIN");
//        //user.setUserPwd("{noop}admin");
//        UserLogin userLogin = new UserLogin();
//        userLogin.setUser(user);
//        return userLogin;
//    }
//}
