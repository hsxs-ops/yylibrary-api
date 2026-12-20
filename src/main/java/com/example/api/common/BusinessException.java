package com.example.api.common;

/**
 * 业务异常：携带业务码 {@code code}（默认 400）与提示信息 {@code message}。
 * 由 {@link GlobalExceptionHandler} 统一转换为 {@link ApiResponse}，并同步 HTTP 状态码。
 */
public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/** 默认业务码：400 参数校验失败 */
	public static final int DEFAULT_CODE = ErrorCode.BAD_REQUEST.getCode();

	/** 业务状态码 */
	private final int code;

	public BusinessException(String message) {
		this(DEFAULT_CODE, message);
	}

	public BusinessException(int code, String message) {
		super(message);
		this.code = code;
	}

	public BusinessException(ErrorCode errorCode) {
		this(errorCode.getCode(), errorCode.getMessage());
	}

	public BusinessException(ErrorCode errorCode, String message) {
		this(errorCode.getCode(), message);
	}

	public int getCode() {
		return code;
	}

	@Override
	public String getMessage() {
		return super.getMessage();
	}

}
