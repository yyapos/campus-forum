package com.shenkong.filter;

import com.shenkong.entity.Merchant;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 下午2:19 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Component
public class JwtMerchantTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtHelper jwtHelper;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader("token");
        if(StringUtils.isEmpty(token)){
            filterChain.doFilter(request,response);
            return;
        }

        if(!StringUtils.hasText(token)){
            filterChain.doFilter(request,response);
            return;
        }
        Integer merchantId;
        try {
            merchantId = jwtHelper.extractUserId(token);
        }catch (Exception e){
            e.printStackTrace();
            response.setStatus(4000000);
            throw new RuntimeException("token非法");
        }
        String redisKey = "login:merchant:"+merchantId;
        Merchant merchant = (Merchant) redisUtil.getValue(redisKey);
        if(Objects.isNull(merchant)){
            System.out.println("redis中不存在用户信息"+redisKey);
            throw  new RuntimeException("用户未登录或已过期，请重新登录");
        }else {
            System.out.println("ridis中存在用户信息:"+merchant.getTel()+"用户昵称"+merchant.getMerchantName());
        }
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(merchant,null,null);
        SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
        filterChain.doFilter(request,response);


    }
}
