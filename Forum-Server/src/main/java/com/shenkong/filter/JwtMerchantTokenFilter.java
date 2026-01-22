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
        //获取token
        String token = request.getHeader("Mtoken");
        String requestUri = request.getRequestURI();

        // 如果是骑手端接口，直接放行
        if (requestUri.startsWith("/riderUser/")) {
            filterChain.doFilter(request, response);
            return;
        }
        //判空token
        if(StringUtils.isEmpty(token)||!StringUtils.hasText(token)){
            filterChain.doFilter(request,response);
            return;
        }
        //从token中取id
        Integer merchantId;
        try {
            merchantId = jwtHelper.extractUserId(token);
        }catch (Exception e){
            e.printStackTrace();
            response.setStatus(4000000);
            throw new RuntimeException("token非法");
        }
        //查redis,获取对象
        String redisKey = "login:merchant:"+merchantId;
        Merchant merchant = (Merchant) redisUtil.getValue(redisKey);
        //判空对象
        if(Objects.isNull(merchant)){
            logger.warn("redis中不存在用户信息"+redisKey);
            throw  new RuntimeException("用户未登录或已过期，请重新登录");
        }else {
            System.out.println("ridis中存在用户信息:"+merchant.getTel()+"用户昵称"+merchant.getMerchantName());
        }
        //存到请求头
        request.setAttribute("currentMerchant",merchant);
        filterChain.doFilter(request,response);


    }
}
