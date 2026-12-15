package com.campus.club.common;

public final class AuthContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static LoginUser requireUser() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException("请先登录后再操作");
        }
        return user;
    }

    public static LoginUser requireAdmin() {
        LoginUser user = requireUser();
        if (!user.isAdmin()) {
            throw new BizException("需要管理员权限");
        }
        return user;
    }
}
