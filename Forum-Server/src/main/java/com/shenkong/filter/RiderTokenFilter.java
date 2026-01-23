package com.shenkong.filter;

import com.alibaba.fastjson.JSON;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * 骑手端 Token 过滤器
 */
@Component
public class RiderTokenFilter extends OncePerRequestFilter {

    // 路径匹配器
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    // 骑手端免 Token 校验的接口
    private static final String[] EXCLUDE_PATHS = {
            "/riderUser/login",
            "/riderUser/register"
    };

    @Autowired
    private JwtHelper jwtHelper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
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

        // 3. Token 校验逻辑
        String token = request.getHeader("token");
        Result<?> errorResult = checkToken(token);

        if (errorResult != null) {
            // Token 无效，返回错误响应
            returnErrorResponse(response, errorResult);
            return;
        }

        // 4. Token 校验通过 → 继续执行过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 判断是否为免校验路径
     */
    private boolean isExcludePath(String requestUri) {
        for (String excludePath : EXCLUDE_PATHS) {
            if (PATH_MATCHER.match(excludePath, requestUri)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Token 校验逻辑
     */
    private Result<?> checkToken(String token) {
        // 1. Token 非空校验
        if (token == null || token.trim().isEmpty()) {
            return Result.error("Token不能为空");
        }

        // 2. JWT 有效性校验
        if (!jwtHelper.verify(token)) {
            return Result.error("Token无效（签名错误/格式错误）");
        }

        // 3. 校验是否在黑名单（已退出登录）
        if (redisUtil.containsKey("rider:token:blacklist:" + token)) {
            return Result.error("Token已失效（已退出登录）");
        }

        // 4. 校验是否为有效登录 Token
        if (!redisUtil.containsKey("rider:token:" + token)) {
            return Result.error("Token已过期，请重新登录");
        }

        // 5. 校验Token是否过期
        if (jwtHelper.isTokenExpired(token)) {
            return Result.error("Token已过期，请重新登录");
        }

        // 校验通过
        return null;
    }

    /**
     * 返回 JSON 格式的错误响应
     */
    private void returnErrorResponse(HttpServletResponse response, Result<?> errorResult) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        PrintWriter writer = response.getWriter();
        writer.write(JSON.toJSONString(errorResult));
        writer.flush();
        writer.close();
    }
}