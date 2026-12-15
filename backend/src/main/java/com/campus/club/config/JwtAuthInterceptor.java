package com.campus.club.config;

import com.campus.club.common.AuthContext;
import com.campus.club.common.JwtService;
import com.campus.club.common.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * API 鉴权拦截器：解析 Bearer Token；/api/admin/** 额外要求 ADMIN 角色。
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtService jwtService;

    public JwtAuthInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            writeError(response, 401, "请先登录后再操作");
            return false;
        }
        LoginUser user = jwtService.parse(header.substring(7).trim());
        if (user == null) {
            writeError(response, 401, "登录已过期，请重新登录");
            return false;
        }
        String path = request.getRequestURI();
        if ((path.equals("/api/admin") || path.startsWith("/api/admin/")) && !user.isAdmin()) {
            writeError(response, 403, "无权限执行该操作");
            return false;
        }
        AuthContext.set(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                Exception ex) {
        AuthContext.clear();
    }

    private void writeError(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + status + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
