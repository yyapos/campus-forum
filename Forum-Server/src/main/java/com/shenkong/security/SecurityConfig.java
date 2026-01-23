package com.shenkong.security;

//import com.shenkong.filter.JwtAuthenticationTokenFilter;
import com.shenkong.filter.JwtAuthenticationTokenFilter;
import com.shenkong.filter.JwtMerchantTokenFilter;
import com.shenkong.filter.JwtPartnerTokenFilter;
import com.shenkong.filter.RiderTokenFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * @Author 写你的名字
 * @Date 2025/11/17 下午7:15 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Configuration
@EnableWebSecurity
@EnableTransactionManagement
//@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    @Autowired
    private JwtAuthenticationTokenFilter jwtAuthenticationTokenFilter;
    @Autowired
    private JwtMerchantTokenFilter jwtMerchantTokenFilter;
    @Autowired
    private JwtPartnerTokenFilter jwtPartnerTokenFilter;
//    @Autowired
//    private PermissionService permissionService;
    @Autowired
    private RiderTokenFilter riderTokenFilter;
    @Autowired
    @Lazy
    private DynamicAuthorizationManager dynamicAuthorizationManager;
    @Bean
    public PasswordEncoder passwordEncoder(){
        return NoOpPasswordEncoder.getInstance();
    }
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth->
                                auth
                                        .requestMatchers("/riderUser/**").permitAll()
                                        .requestMatchers("/user/login","/entry/in").permitAll()
                                        .requestMatchers("/images/partners/**","/static/**").permitAll()
                                        .requestMatchers("/wx/**").permitAll()
                                        .requestMatchers("/personal/**").permitAll()
                                        .requestMatchers("/app/**").permitAll()
                                        .anyRequest().access(dynamicAuthorizationManager)

                )
                .cors(cors->cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf->csrf.disable());
        http.addFilterBefore(riderTokenFilter, UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtPartnerTokenFilter,UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtMerchantTokenFilter,UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jwtAuthenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    // 定义CORS具体规则
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 允许的前端域名（生产环境需指定具体域名，避免*）
        configuration.setAllowedOrigins(Collections.singletonList("*"));
        // 允许的请求方法（GET、POST等）
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许的请求头（包括自定义头，如JWT的Authorization）
        configuration.setAllowedHeaders(Collections.singletonList("*"));
        // 允许前端获取的响应头
        configuration.setExposedHeaders(Arrays.asList("Authorization"));
        // 是否允许携带Cookie（跨域请求默认不携带，如需开启需前后端配合）
        configuration.setAllowCredentials(false);
        // 预检请求的缓存时间（避免频繁预检）
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有接口生效
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
