//package com.shenkong.security;
//
//import com.shenkong.filter.JwtAuthenticationFilter;
//import com.shenkong.hanlder.MyAccessDeniedHandler;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//
///**
// * @Author: shenkong_wang
// * @Description: TODO
// * @Date: 2025/11/8  9:24
// * @Version: 1.0
// */
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//    //密码编码器配置（passwordEncoder()）,Spring Security 在认证时（如比对用户输入密码与数据库存储密码）会自动使用该编码器，避免明文密码处理。
//    @Bean
//    public BCryptPasswordEncoder bCryptPasswordEncoder(){
//        return new BCryptPasswordEncoder();
//    }
//
//
//    @Autowired
//    public JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception{
//        return authenticationConfiguration.getAuthenticationManager();
//    }
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http, MyAccessDeniedHandler myAccessDeniedHandler) throws Exception{
//        //就是因为csrf，没有权限也不跳转登录页，我们重新按照了自己的方法，不早走原本的接口了
//        http.csrf(x->x.disable())
//                .authorizeHttpRequests(request ->{
//                    request
//                            .requestMatchers("/users/show").permitAll()    //放过
//                            //.requestMatchers("/users/login").permitAll()
//                            .requestMatchers("/images/**").permitAll()
//                            .requestMatchers("/page/**").permitAll()
//                            .requestMatchers("/users").hasRole("ADMIN")
//                            .anyRequest().authenticated();//放过前三个请求（login和图片和静态页面，然后其他的任何请求都拦截
//                   // request.requestMatchers("/users/hello").authenticated();//对谁产生验证
//                });
//        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
//                .exceptionHandling(ex -> ex.accessDeniedHandler(myAccessDeniedHandler));
//        return http.build();
//    }
//}
