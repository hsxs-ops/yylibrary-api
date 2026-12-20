package com.example.api.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.common.ApiResponse;
import com.example.api.dto.ResetPasswordDTO;
import com.example.api.dto.StatusDTO;
import com.example.api.security.RequireRole;
import com.example.api.service.UserService;
import com.example.api.vo.UserVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端读者接口（/api/admin/users，仅 LIBRARIAN；仅针对 READER）。
 */
@RestController
@RequestMapping("/api/admin/users")
@Validated
@RequireRole("LIBRARIAN")
public class AdminUserController {

	private final UserService userService;

	public AdminUserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public ApiResponse<IPage<UserVO>> list(
			@RequestParam(required = false) @Size(max = 100, message = "关键字长度不能超过 100") String keyword,
			@RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为 1") Integer page,
			@RequestParam(defaultValue = "10") @Min(value = 1, message = "每页条数最小为 1")
			@Max(value = 50, message = "每页条数最大为 50") Integer size) {
		return ApiResponse.ok(userService.pageReaders(keyword, page, size));
	}

	@PutMapping("/{id}/status")
	public ApiResponse<UserVO> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
		return ApiResponse.ok(userService.updateReaderStatus(id, dto.getStatus()));
	}

	@PutMapping("/{id}/password")
	public ApiResponse<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordDTO dto) {
		userService.resetReaderPassword(id, dto.getNewPassword());
		return ApiResponse.ok();
	}

}
