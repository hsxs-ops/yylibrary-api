package com.example.api.controller;

import com.example.api.common.ApiResponse;
import com.example.api.dto.LoginDTO;
import com.example.api.dto.PasswordDTO;
import com.example.api.dto.RegisterDTO;
import com.example.api.service.AuthService;
import com.example.api.service.UserService;
import com.example.api.vo.LoginVO;
import com.example.api.vo.UserVO;
import jakarta.validation.Valid;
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
	public ApiResponse<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
		return ApiResponse.ok(authService.login(dto));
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
