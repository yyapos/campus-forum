package com.shenkong.filter;


import com.shenkong.entity.Partner;
import com.shenkong.exception.MerchantTokenException;
import com.shenkong.exception.PartnerTokenException;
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
    // 合伙人端固定端标识
    private static final String TARGET_CLIENT_TYPE = "partner";
    private static final String RIDER_PATH_PREFIX = "/riderUser/";     // 骑手端

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestUri = request.getRequestURI();
        logger.debug("当前请求路径：{}"+ requestUri);

        // 核心逻辑：放行 骑手路径 + 商家路径 + 非合伙人路径 → 仅拦截合伙人路径
        if (requestUri.startsWith(RIDER_PATH_PREFIX)) { // 非合伙人路径
            filterChain.doFilter(request, response);
            return;
        }
        String token = request.getHeader("Ptoken");
        System.out.println("Ptoken = " + token);

        if (!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }
        // 校验Token端标识
        String clientType = jwtHelper.extractClientType(token);
        if (clientType == null || !TARGET_CLIENT_TYPE.equals(clientType)) {
            throw new PartnerTokenException( "非法的合伙人 Token");

        }
       //校验Token有效性
        if (!jwtHelper.verify(token) || jwtHelper.isTokenExpired(token)) {
            throw new PartnerTokenException("合伙人 Token 已过期或无效");

        }
        Integer partnerId;
        try {
            partnerId = jwtHelper.extractUserId(token);
        }catch (Exception e){
            logger.error("提取合伙人ID失败：", e);
            throw new PartnerTokenException("token非法");

        }
        String redisKey = "login:partner:"+partnerId;
        Partner partner = (Partner) redisUtil.getValue(redisKey);
        if(Objects.isNull(partner)){
            logger.warn("redis中不存在用户信息"+redisKey);
            throw new PartnerTokenException("合伙人未登录或已过期，请重新登录");
        }else {
            logger.info("ridis中存在用户信息:"+partner.getTel()+"用户昵称"+partner.getPartnerName());
        }
        request.setAttribute("currentPartner",partner);
        filterChain.doFilter(request,response);
    }

}
