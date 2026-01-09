//package com.shenkong.filter;
//
//import com.alibaba.fastjson.JSON;
//import com.shenkong.util.JwtHelper;
//import com.shenkong.util.RedisUtil;
//import com.shenkong.util.Result;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Component;
//import org.springframework.util.AntPathMatcher;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.io.PrintWriter;
//
///**
// * 骑手端 Token 过滤器（仅拦截/riderUser/**，不影响其他端）
// */
//@Component
//public class RiderTokenFilter extends OncePerRequestFilter {
//
//    // 路径匹配器（Spring 内置，支持通配符）
//    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();
//
//    // 1. 仅拦截骑手端接口前缀
//    private static final String RIDER_PREFIX = "/riderUser/";
//    // 2. 骑手端免 Token 校验的接口（登录、注册）
//    private static final String[] EXCLUDE_PATHS = {
//            "/riderUser/login",
//            "/riderUser/register"
//    };
//
//    @Autowired
//    private JwtHelper jwtHelper;
//    @Autowired
//    private RedisUtil redisUtil;
//
//    // Token 前缀（和 RiderUserServiceImpl 保持一致）
//    private static final String REDIS_TOKEN_PREFIX = "rider:token:";
//    private static final String REDIS_TOKEN_BLACKLIST_PREFIX = "rider:token:blacklist:";
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//        String requestUri = request.getRequestURI();
//
//        // ========== 第一步：判断是否需要拦截 ==========
//        // 1. 非骑手端接口 → 直接放行（不影响其他端代码）
//        if (!requestUri.startsWith(RIDER_PREFIX)) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//        // 2. 骑手端免校验接口 → 直接放行（登录、注册）
//        if (isExcludePath(requestUri)) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        // ========== 第二步：Token 校验 ==========
//        String token = request.getHeader("token");
//        Result<?> errorResult = checkToken(token);
//        // Token 无效 → 返回错误结果
//        if (errorResult != null) {
//            returnErrorResponse(response, errorResult);
//            return;
//        }
//
//        // ========== 第三步：Token 有效 → 放行 ==========
//        filterChain.doFilter(request, response);
//    }
//
//    /**
//     * 判断是否为免校验路径
//     */
//    private boolean isExcludePath(String requestUri) {
//        for (String excludePath : EXCLUDE_PATHS) {
//            if (PATH_MATCHER.match(excludePath, requestUri)) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    /**
//     * Token 校验逻辑（复用现有规则，和 RiderUserServiceImpl 一致）
//     * @return 校验失败返回 Result 错误对象，成功返回 null
//     */
//    private Result<?> checkToken(String token) {
//        // 1. Token 非空校验
//        if (token == null || token.trim().isEmpty()) {
//            return Result.error("Token不能为空");
//        }
//        // 2. JWT 有效性校验
//        if (!jwtHelper.verify(token)) {
//            return Result.error("Token无效（签名错误/格式错误）");
//        }
//        // 3. 校验是否在黑名单（已退出登录）
//        if (redisUtil.containsKey(REDIS_TOKEN_BLACKLIST_PREFIX + token)) {
//            return Result.error("Token已失效（已退出登录）");
//        }
//        // 4. 校验是否为有效登录 Token
//        if (!redisUtil.containsKey(REDIS_TOKEN_PREFIX + token)) {
//            return Result.error("Token已过期，请重新登录");
//        }
//        // 5. 校验Token是否过期（双重保险）
//        if (jwtHelper.isTokenExpired(token)) {
//            return Result.error("Token已过期，请重新登录");
//        }
//        // 校验通过
//        return null;
//    }
//
//    /**
//     * 返回 JSON 格式的错误响应
//     */
//    private void returnErrorResponse(HttpServletResponse response, Result<?> errorResult) throws IOException {
//        response.setCharacterEncoding("UTF-8");
//        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
//        PrintWriter writer = response.getWriter();
//        writer.write(JSON.toJSONString(errorResult));
//        writer.flush();
//        writer.close();
//    }
//}