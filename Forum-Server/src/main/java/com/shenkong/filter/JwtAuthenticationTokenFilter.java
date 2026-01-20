package com.shenkong.filter;

import com.shenkong.security.UserLogin;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author 写你的名字
 * @Date 2025/11/28 下午7:57 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtHelper jwtHelper;
    @Autowired
    private RedisUtil redisUtil;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token =request.getHeader("token");
        String requestUri = request.getRequestURI();

        // 如果是骑手端接口，直接放行
        if (requestUri.startsWith("/riderUser/")) {
            filterChain.doFilter(request, response);
            return;
        }

        if(StringUtils.isEmpty(token)){
            filterChain.doFilter(request,response);
            return;
        }
        Integer userId;
        try {
            userId = jwtHelper.extractUserId(token);
        }catch (Exception e){
            e.printStackTrace();
            response.setStatus(401);
            throw new RuntimeException("token非法");
        }
        //从redis中获取用户信息
        String rediskey ="login:user:"+userId;
        UserLogin login = (UserLogin)redisUtil.getValue(rediskey);
        if(Objects.isNull(login)){
            System.out.println("redis中不存在用户信息,key"+rediskey);
            throw new RuntimeException("用户未登录");
        }else {
            System.out.println("redis中存在用户的信息,key:"+login.getUser().getAccount());
        }
        List<SimpleGrantedAuthority> authorities = login.getPermissionList().stream().filter(StringUtils::hasText)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(login,null,authorities);
        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
        filterChain.doFilter(request,response);
    }
}
