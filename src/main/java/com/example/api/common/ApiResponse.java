package com.example.api.common;

/**
 * 统一响应体。
 * <p>
 * 契约：{@code {"code":0,"message":"ok","data":{}}}，{@code code == 0} 表示成功。
 * 不依赖 Lombok，手写 getter/setter 以保证 Jackson 序列化稳定。
 *
 * @param <T> 业务数据类型
 */
public class ApiResponse<T> {

	/** 业务状态码，0 表示成功，其余见 {@link ErrorCode} */
	private int code;

	/** 提示信息，成功时固定为 "ok" */
	private String message;

	/** 业务数据，失败时为 null */
	private T data;

	public ApiResponse() {
	}

	public ApiResponse(int code, String message, T data) {
		this.code = code;
		this.message = message;
		this.data = data;
	}

	/** 成功，无数据（data 为 null） */
	public static <T> ApiResponse<T> ok() {
		return new ApiResponse<>(ErrorCode.SUCCESS.getCode(), "ok", null);
	}

	/** 成功，携带数据 */
	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<>(ErrorCode.SUCCESS.getCode(), "ok", data);
	}

	/** 失败，data 为 null */
	public static <T> ApiResponse<T> error(int code, String message) {
		return new ApiResponse<>(code, message, null);
	}

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

}
