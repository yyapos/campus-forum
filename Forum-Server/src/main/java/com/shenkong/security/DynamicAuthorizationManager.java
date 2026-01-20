package com.shenkong.security;

import com.beust.ah.A;
import com.shenkong.entity.Partner;
import com.shenkong.service.MenuService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

@Component
public class DynamicAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    @Autowired
    private MenuService menuService;

    /**
     * 权限校验核心方法（Spring Security 6.x 正确写法）
     */
    @Override
    public AuthorizationDecision check(Supplier<Authentication> authenticationSupplier, RequestAuthorizationContext context) {
        // 1. 获取当前请求和认证信息
        Authentication authentication = authenticationSupplier.get();
        // 2. 未认证用户（匿名用户/未登录）：拒绝访问
        if (Objects.isNull(authentication) || !authentication.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }
        //商户端直接放行
        if(authentication.getPrincipal() instanceof MerchantLogin){
            return new AuthorizationDecision(true);
        }
        //合伙人端直接放行
        if(authentication.getPrincipal() instanceof PartnerLogin){
            return new AuthorizationDecision((true));
        }
        // 3. 超级管理员（拥有 *:*:* 权限）：直接放行
        boolean isSuperAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("*:*:*"::equals);
        if (isSuperAdmin) {
            return new AuthorizationDecision(true);
        }

        // 4. 获取请求路径对应的权限标识
        HttpServletRequest request = context.getRequest();
        String requestUrl = request.getRequestURI();
        List<String> requiredPerms = menuService.getPermByRequestUrl(requestUrl);


        // 5. 数据库未配置权限的接口：直接放行（无需权限控制）
        if (requiredPerms.isEmpty()) {
            return new AuthorizationDecision(true);
        }

        // 6. 校验用户是否拥有任一所需权限（用户权限列表包含即可）
        boolean hasPermission = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(requiredPerms::contains);

        return new AuthorizationDecision(hasPermission);
    }

    @Override
    public void verify(Supplier<Authentication> authenticationSupplier, RequestAuthorizationContext context) {
        AuthorizationManager.super.verify(authenticationSupplier, context);
    }
}