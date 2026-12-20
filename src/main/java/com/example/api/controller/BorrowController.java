package com.example.api.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.common.ApiResponse;
import com.example.api.dto.BorrowDTO;
import com.example.api.service.BorrowService;
import com.example.api.vo.BorrowRecordVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 读者借阅接口（/api/borrows，需登录）。
 */
@RestController
@RequestMapping("/api/borrows")
@Validated
public class BorrowController {

	private final BorrowService borrowService;

	public BorrowController(BorrowService borrowService) {
		this.borrowService = borrowService;
	}

	@PostMapping
	public ApiResponse<BorrowRecordVO> borrow(@Valid @RequestBody BorrowDTO dto) {
		return ApiResponse.ok(borrowService.borrow(dto));
	}

	@GetMapping("/my")
	public ApiResponse<IPage<BorrowRecordVO>> my(
			@RequestParam(required = false) String status,
			@RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为 1") Integer page,
			@RequestParam(defaultValue = "10") @Min(value = 1, message = "每页条数最小为 1")
			@Max(value = 50, message = "每页条数最大为 50") Integer size) {
		return ApiResponse.ok(borrowService.pageMy(status, page, size));
	}

	@PutMapping("/{id}/renew")
	public ApiResponse<BorrowRecordVO> renew(@PathVariable Long id) {
		return ApiResponse.ok(borrowService.renew(id));
	}

	@PutMapping("/{id}/return")
	public ApiResponse<BorrowRecordVO> returnBook(@PathVariable Long id) {
		return ApiResponse.ok(borrowService.returnBook(id));
	}

}
