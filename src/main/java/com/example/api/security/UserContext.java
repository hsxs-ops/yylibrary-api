package com.example.api.security;

import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;

/**
 * 当前请求用户上下文（ThreadLocal），由 AuthInterceptor 写入并在 afterCompletion 清理。
 */
public final class UserContext {

	private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

	private UserContext() {
	}

	public static void set(LoginUser user) {
		HOLDER.set(user);
	}

	/** 获取当前登录用户；未登录抛 401 */
	public static LoginUser get() {
		LoginUser user = HOLDER.get();
		if (user == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "未登录或登录已失效");
		}
		return user;
	}

	public static Long getUserId() {
		return get().userId();
	}

	public static String getRole() {
		return get().role();
	}

	public static void clear() {
		HOLDER.remove();
	}

}
