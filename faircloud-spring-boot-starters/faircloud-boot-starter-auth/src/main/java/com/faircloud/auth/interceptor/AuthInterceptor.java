package com.faircloud.auth.interceptor;

import com.faircloud.shared.toolkit.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 上下文拦截器 — 从 JWT 中提取用户信息并写入 SecurityUtils
 *
 * @author Felix Cheng
 */
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken token) {
            Jwt jwt = token.getToken();
            SecurityUtils.UserInfo user = new SecurityUtils.UserInfo();
            user.setUserId(claimAsLong(jwt, "sub"));
            user.setAccountId(claimAsLong(jwt, "account_id"));
            user.setUsername(jwt.getClaimAsString("preferred_username"));
            SecurityUtils.setUserInfo(user);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        SecurityUtils.clear();
    }

    private static @Nullable Long claimAsLong(Jwt jwt, String name) {
        String value = jwt.getClaimAsString(name);
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            log.warn("JWT claim [{}] not a valid Long: {}", name, value);
            return null;
        }
    }
}
