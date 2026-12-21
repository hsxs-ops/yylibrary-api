package com.example.api.common;

/**
 * 统一错误码枚举（与 docs/BUSINESS-CONTRACT.md §3 错误码表一致）。
 * <p>
 * HTTP 状态码与 code 保持同步；1xxx 为业务错误码，返回 HTTP 200 + code=1xxx。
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
	INTERNAL_ERROR(500, "系统错误"),

	/** 该图书库存不足 */
	STOCK_INSUFFICIENT(1001, "该图书库存不足"),

	/** 超出借阅上限（最多 5 本） */
	BORROW_LIMIT_EXCEEDED(1002, "超出借阅上限（最多 5 本）"),

	/** 存在逾期未还图书，请先归还 */
	HAS_OVERDUE(1003, "存在逾期未还图书，请先归还"),

	/** 该借阅记录不可续借 */
	RENEW_NOT_ALLOWED(1004, "该借阅记录不可续借"),

	/** 您已借阅该图书且尚未归还 */
	DUPLICATE_BORROW(1005, "您已借阅该图书且尚未归还"),

	/** 图书不存在或已下架 */
	BOOK_NOT_FOUND(1006, "图书不存在或已下架"),

	/** 借阅记录不存在 */
	BORROW_NOT_FOUND(1007, "借阅记录不存在"),

	/** 无权操作他人的借阅记录 */
	BORROW_NOT_OWNED(1008, "无权操作他人的借阅记录"),

	/** 该图书存在借阅记录，无法删除，请改为下架 */
	BOOK_HAS_ACTIVE_BORROW(1009, "该图书存在借阅记录，无法删除，请改为下架"),

	/** 该分类下存在图书，无法删除 */
	CATEGORY_HAS_BOOKS(1010, "该分类下存在图书，无法删除"),

	/** 用户名已存在 */
	USERNAME_EXISTS(1011, "用户名已存在"),

	/** 原密码错误 */
	OLD_PASSWORD_INCORRECT(1012, "原密码错误"),

	/** 账号已被禁用 */
	ACCOUNT_DISABLED(1013, "账号已被禁用"),

	/** 总库存不能小于当前在借数量 */
	STOCK_BELOW_BORROWED(1014, "总库存不能小于当前在借数量"),

	/** ISBN 已存在 */
	ISBN_EXISTS(1015, "ISBN 已存在"),

	/** 借阅记录当前状态不允许该操作 */
	BORROW_STATE_INVALID(1016, "借阅记录当前状态不允许该操作"),

	/** 分类不存在 */
	CATEGORY_NOT_FOUND(1017, "分类不存在"),

	/** 分类名称已存在 */
	CATEGORY_NAME_EXISTS(1018, "分类名称已存在"),

	/** 读者不存在 */
	READER_NOT_FOUND(1019, "读者不存在"),

	/** 用户名或密码错误 */
	LOGIN_FAILED(1020, "用户名或密码错误"),

	/** Cloudflare Turnstile 人机验证未通过 */
	TURNSTILE_FAILED(1021, "人机验证未通过，请重试"),

	/** 电子书不存在或已下架 */
	EBOOK_NOT_FOUND(1022, "电子书不存在或已下架"),

	/** 电子书内容暂不可用 */
	EBOOK_CONTENT_UNAVAILABLE(1023, "电子书内容暂不可用，请稍后再试");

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
