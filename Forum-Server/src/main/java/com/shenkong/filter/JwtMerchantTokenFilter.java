package com.shenkong.filter;

import com.shenkong.entity.Merchant;
import com.shenkong.exception.MerchantTokenException;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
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
    private static final String TARGET_CLIENT_TYPE = "merchant";
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String requestUri = request.getRequestURI();

        // 非商家端路径（用户端/合伙人端/骑手端/后台端）：直接放行，不做任何校验
        if ( requestUri.startsWith("/riderUser/")) {
            filterChain.doFilter(request, response);
            return;
        }
        // 仅处理商家端规范路径（/merchant/**）：开始校验 Mtoken
        //获取token
        String token = request.getHeader("Mtoken");
        System.out.println("Mtoken = " + token);
        //判空token
        if(!StringUtils.hasText(token)){
            filterChain.doFilter(request, response);

            return;
        }
        // 校验 Token 端标识（防止其他端 Token 混入）
        String clientType = jwtHelper.extractClientType(token);
        if (clientType == null || !TARGET_CLIENT_TYPE.equals(clientType)) {
            throw new MerchantTokenException("非法的商家 Token");
        }


        // 校验 Token 有效性
        if (!jwtHelper.verify(token) || jwtHelper.isTokenExpired(token)) {
        throw new MerchantTokenException("商家 Token 已过期或无效");
        }

        //从token中取id
        Integer merchantId;
        try {
            merchantId = jwtHelper.extractUserId(token);
        }catch (Exception e){
            logger.error("提取商家ID失败：", e);
            throw new MerchantTokenException("token非法");
        }
        //查redis,获取对象
        String redisKey = "login:merchant:"+merchantId;
        Merchant merchant = (Merchant) redisUtil.getValue(redisKey);
        //判空对象
        if(Objects.isNull(merchant)){
            logger.warn("redis中不存在用户信息"+redisKey);
            throw new MerchantTokenException("商家未登录或已过期，请重新登录");
        }else {
            logger.info("Redis中存在商家信息：{}，商家名称：{}"+ merchant.getTel()+merchant.getMerchantName());        }
        //存到请求头
        request.setAttribute("currentMerchant",merchant);
        filterChain.doFilter(request,response);
    }

}
