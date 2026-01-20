package com.shenkong.filter;


import com.shenkong.entity.Partner;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;

/**
 * @Author 写你的名字
 * @Date 2026/1/19 上午11:37 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Component
public class JwtPartnerTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtHelper jwtHelper;
    @Autowired
    private RedisUtil redisUtil;
    // 路径匹配器
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    // 骑手端免 Token 校验的接口
    private static final String[] EXCLUDE_PATHS = {
            "/app/partner/**",
    };
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = request.getHeader("token");
        String requestUri = request.getRequestURI();

        // 1. 如果不是骑手端接口 → 直接放行
        if (!requestUri.startsWith("/riderUser/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 如果是免校验接口 → 直接放行
        if (isExcludePath(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }
        if(StringUtils.isEmpty(token)||!StringUtils.hasText(token)){
            filterChain.doFilter(request,response);
            return;
        }
        Integer partnerId;
        try {
            partnerId = jwtHelper.extractUserId(token);
        }catch (Exception e){
            e.printStackTrace();
            response.setStatus(4000000);
            throw new RuntimeException("token非法");
        }
        String redisKey = "login:partner:"+partnerId;
        Partner partner = (Partner) redisUtil.getValue(redisKey);
        if(Objects.isNull(partner)){
            logger.warn("redis中不存在用户信息"+redisKey);
            throw  new RuntimeException("用户未登录或已过期，请重新登录");
        }else {
            System.out.println("ridis中存在用户信息:"+partner.getTel()+"用户昵称"+partner.getPartnerName());
        }
        request.setAttribute("currentPartner",partner);
        filterChain.doFilter(request,response);
    }
    private boolean isExcludePath(String requestUri) {
        for (String excludePath : EXCLUDE_PATHS) {
            if (PATH_MATCHER.match(excludePath, requestUri)) {
                return true;
            }
        }
        return false;
    }

}
