package com.example.aifoodheritage.util;

import com.example.aifoodheritage.exception.BusinessException;

public class AuthUtils {

    private AuthUtils() {
    }

    public static void requireLogin() {
        if (UserContext.getUserId() == null) {
            throw new BusinessException(401, "请先登录");
        }
    }

    public static void requireAdmin() {
        requireLogin();
        if (!"admin".equals(UserContext.getRole())) {
            throw new BusinessException(403, "无管理员权限");
        }
    }
}
