package com.example.api.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：统一返回 {@link ApiResponse}，且 HTTP 状态码与业务 code 同步。
 * <p>
 * 约定：
 * <ul>
 *   <li>{@link BusinessException}：按 code 映射 HTTP 状态（400/401/403/404/409/500 等）</li>
 *   <li>参数校验 / 请求体不可读 / 缺少参数：400</li>
 *   <li>静态资源或处理器不存在：404</li>
 *   <li>请求方法不支持：HTTP 405，body code 同为 405（契约错误码表未列 405，按“HTTP 与 code 同步”原则补充）</li>
 *   <li>其他未捕获异常：500，仅记录 error 日志，不向客户端泄漏堆栈</li>
 * </ul>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/**
	 * 业务异常：1xxx 业务码返回 HTTP 200；其余 code 映射 HTTP 状态，无法映射为 4xx/5xx 时回退 400。
	 */
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
		log.warn("Business exception: code={}, message={}", ex.getCode(), ex.getMessage());
		if (ex.getCode() >= 1000) {
			return ResponseEntity.ok(ApiResponse.error(ex.getCode(), ex.getMessage()));
		}
		HttpStatus status = resolveStatus(ex.getCode());
		return ResponseEntity.status(status).body(ApiResponse.error(ex.getCode(), ex.getMessage()));
	}

	/**
	 * 路径 / 查询参数类型不匹配（如 id、categoryId 非数字）→ 400。
	 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		return badRequest("参数类型错误: " + ex.getName());
	}

	/**
	 * @RequestBody 参数校验失败（MethodArgumentNotValidException 是 BindException 的子类，单独声明便于阅读）。
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
		return badRequest(firstErrorMessage(ex));
	}

	/**
	 * 表单 / 查询参数绑定校验失败。
	 */
	@ExceptionHandler(BindException.class)
	public ResponseEntity<ApiResponse<Void>> handleBindException(BindException ex) {
		return badRequest(firstErrorMessage(ex));
	}

	/**
	 * 方法参数上的约束校验失败（如 @RequestParam @NotBlank）。
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException ex) {
		String message = ex.getConstraintViolations().stream()
				.findFirst()
				.map(ConstraintViolation::getMessage)
				.filter(msg -> msg != null && !msg.isBlank())
				.orElse(ErrorCode.BAD_REQUEST.getMessage());
		return badRequest(message);
	}

	/**
	 * 请求体缺失或 JSON 格式错误。
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
		log.warn("Unreadable request body: {}", ex.getMessage());
		return badRequest("请求体格式错误");
	}

	/**
	 * Spring 6.1+ 控制器方法参数校验失败（无 @Validated 代理时）→ 400。
	 */
	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ApiResponse<Void>> handleHandlerMethodValidation(HandlerMethodValidationException ex) {
		String message = ex.getAllErrors().stream()
				.findFirst()
				.map(error -> error.getDefaultMessage())
				.filter(msg -> msg != null && !msg.isBlank())
				.orElse(ErrorCode.BAD_REQUEST.getMessage());
		return badRequest(message);
	}

	/**
	 * 缺少必填请求参数。
	 */
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameter(
			MissingServletRequestParameterException ex) {
		return badRequest("缺少必要参数: " + ex.getParameterName());
	}

	/**
	 * 未匹配到静态资源（Spring Boot 3.2+ 默认行为）→ 404。
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNoResourceFound(NoResourceFoundException ex) {
		log.debug("No resource found: {}", ex.getResourcePath());
		return notFound();
	}

	/**
	 * 未匹配到处理器 → 404。
	 */
	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNoHandlerFound(NoHandlerFoundException ex) {
		log.debug("No handler found: {} {}", ex.getHttpMethod(), ex.getRequestURL());
		return notFound();
	}

	/**
	 * 请求方法不支持 → HTTP 405，code 同步为 405。
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
		log.warn("Request method not supported: {}", ex.getMethod());
		return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
				.body(ApiResponse.error(HttpStatus.METHOD_NOT_ALLOWED.value(), "请求方法不支持: " + ex.getMethod()));
	}

	/**
	 * 兜底异常 → 500，仅记录日志，不向客户端返回异常细节。
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
		log.error("Unhandled exception", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(ApiResponse.error(ErrorCode.INTERNAL_ERROR.getCode(), ErrorCode.INTERNAL_ERROR.getMessage()));
	}

	private ResponseEntity<ApiResponse<Void>> badRequest(String message) {
		log.warn("Bad request: {}", message);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(ApiResponse.error(ErrorCode.BAD_REQUEST.getCode(), message));
	}

	private ResponseEntity<ApiResponse<Void>> notFound() {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(ApiResponse.error(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage()));
	}

	/**
	 * 取第一条字段错误消息；没有字段错误时取全局错误，再退化为默认文案。
	 */
	private String firstErrorMessage(BindException ex) {
		FieldError fieldError = ex.getBindingResult().getFieldError();
		if (fieldError != null && fieldError.getDefaultMessage() != null && !fieldError.getDefaultMessage().isBlank()) {
			return fieldError.getDefaultMessage();
		}
		ObjectError globalError = ex.getBindingResult().getGlobalError();
		if (globalError != null && globalError.getDefaultMessage() != null && !globalError.getDefaultMessage().isBlank()) {
			return globalError.getDefaultMessage();
		}
		return ErrorCode.BAD_REQUEST.getMessage();
	}

	private HttpStatus resolveStatus(int code) {
		HttpStatus status = HttpStatus.resolve(code);
		if (status == null || !status.isError()) {
			return HttpStatus.BAD_REQUEST;
		}
		return status;
	}

}
