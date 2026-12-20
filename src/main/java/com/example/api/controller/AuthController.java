package com.example.api.controller;

import com.example.api.common.ApiResponse;
import com.example.api.dto.LoginDTO;
import com.example.api.dto.PasswordDTO;
import com.example.api.dto.RegisterDTO;
import com.example.api.service.AuthService;
import com.example.api.service.UserService;
import com.example.api.vo.LoginVO;
import com.example.api.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证与当前用户接口（/api/auth）。
 */
@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

	private final AuthService authService;

	private final UserService userService;

	public AuthController(AuthService authService, UserService userService) {
		this.authService = authService;
		this.userService = userService;
	}

	@PostMapping("/register")
	public ApiResponse<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
		return ApiResponse.ok(authService.register(dto));
	}

	@PostMapping("/login")
	public ApiResponse<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
		return ApiResponse.ok(authService.login(dto, resolveClientIp(request)));
	}

	/** Cloudflare 边缘注入的真实客户端 IP 请求头（经 Cloudflare Tunnel 回源时最可信） */
	private static final String CF_CONNECTING_IP_HEADER = "CF-Connecting-IP";

	private static final String X_FORWARDED_FOR_HEADER = "X-Forwarded-For";

	private static final int MAX_IP_LENGTH = 64;

	/**
	 * 解析客户端 IP，供 Turnstile 服务端校验的 remoteip 字段使用：
	 * 优先 CF-Connecting-IP，其次 X-Forwarded-For 首个地址，最后 remoteAddr。
	 */
	private static String resolveClientIp(HttpServletRequest request) {
		String ip = request.getHeader(CF_CONNECTING_IP_HEADER);
		if (!StringUtils.hasText(ip)) {
			String forwarded = request.getHeader(X_FORWARDED_FOR_HEADER);
			if (StringUtils.hasText(forwarded)) {
				ip = forwarded.split(",", 2)[0];
			}
		}
		if (!StringUtils.hasText(ip)) {
			ip = request.getRemoteAddr();
		}
		if (!StringUtils.hasText(ip)) {
			return null;
		}
		String trimmed = ip.trim();
		return trimmed.length() > MAX_IP_LENGTH ? trimmed.substring(0, MAX_IP_LENGTH) : trimmed;
	}

	@GetMapping("/me")
	public ApiResponse<UserVO> me() {
		return ApiResponse.ok(userService.getCurrentUser());
	}

	@PutMapping("/password")
	public ApiResponse<Void> changePassword(@Valid @RequestBody PasswordDTO dto) {
		userService.changePassword(dto);
		return ApiResponse.ok();
	}

}
