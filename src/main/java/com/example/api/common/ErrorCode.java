package com.example.api.common;

/**
 * 统一错误码枚举（与 docs/PLAN-AND-CONTRACT.md §3 错误码表一致）。
 * <p>
 * HTTP 状态码与 code 保持同步；405 为框架层补充（方法不允许），见 README 错误码表。
 */
public enum ErrorCode {

	/** 成功 */
	SUCCESS(0, "ok"),

	/** 参数校验失败 */
	BAD_REQUEST(400, "参数校验失败"),

	/** 未认证或登录已失效 */
	UNAUTHORIZED(401, "未认证或登录已失效"),

	/** 无权限 */
	FORBIDDEN(403, "无权限"),

	/** 资源不存在 */
	NOT_FOUND(404, "资源不存在"),

	/** 冲突（预留） */
	CONFLICT(409, "资源冲突"),

	/** 系统错误 */
	INTERNAL_ERROR(500, "系统错误");

	private final int code;

	private final String message;

	ErrorCode(int code, String message) {
		this.code = code;
		this.message = message;
	}

	public int getCode() {
		return code;
	}

	public String getMessage() {
		return message;
	}

}
