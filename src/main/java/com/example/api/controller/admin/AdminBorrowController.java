package com.example.api.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.common.ApiResponse;
import com.example.api.security.RequireRole;
import com.example.api.service.BorrowService;
import com.example.api.vo.BorrowRecordVO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端借阅接口（/api/admin/borrows，仅 LIBRARIAN）。
 */
@RestController
@RequestMapping("/api/admin/borrows")
@Validated
@RequireRole("LIBRARIAN")
public class AdminBorrowController {

	private final BorrowService borrowService;

	public AdminBorrowController(BorrowService borrowService) {
		this.borrowService = borrowService;
	}

	@GetMapping
	public ApiResponse<IPage<BorrowRecordVO>> list(
			@RequestParam(required = false) String status,
			@RequestParam(required = false) @Size(max = 100, message = "关键字长度不能超过 100") String keyword,
			@RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为 1") Integer page,
			@RequestParam(defaultValue = "10") @Min(value = 1, message = "每页条数最小为 1")
			@Max(value = 50, message = "每页条数最大为 50") Integer size) {
		return ApiResponse.ok(borrowService.pageAdmin(status, keyword, page, size));
	}

	@PutMapping("/{id}/return")
	public ApiResponse<BorrowRecordVO> returnBook(@PathVariable Long id) {
		return ApiResponse.ok(borrowService.adminReturn(id));
	}

}
