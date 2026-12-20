package com.example.api.controller;

import com.example.api.common.ApiResponse;
import com.example.api.dto.ProfileDTO;
import com.example.api.service.UserService;
import com.example.api.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前用户资料接口（/api/user）。
 */
@RestController
@RequestMapping("/api/user")
@Validated
public class UserController {

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PutMapping("/profile")
	public ApiResponse<UserVO> updateProfile(@Valid @RequestBody ProfileDTO dto) {
		return ApiResponse.ok(userService.updateProfile(dto));
	}

}
