package com.example.aifoodheritage.interceptor;

import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.util.JwtUtils;
import com.example.aifoodheritage.util.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    public JwtAuthInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录或 token 缺失");
        }
        String token = authorization.substring(7);
        try {
            Claims claims = jwtUtils.parseToken(token);
            Long userId = Long.valueOf(claims.get("userId").toString());
            String username = String.valueOf(claims.get("username"));
            String role = String.valueOf(claims.get("role"));
            UserContext.set(new UserContext.LoginUser(userId, username, role));
            return true;
        } catch (Exception e) {
            throw new BusinessException(401, "token 无效或已过期");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
