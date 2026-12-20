package com.example.api.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.common.ApiResponse;
import com.example.api.dto.BookSaveDTO;
import com.example.api.dto.StatusDTO;
import com.example.api.security.RequireRole;
import com.example.api.service.BookService;
import com.example.api.vo.BookVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端图书接口（/api/admin/books，仅 LIBRARIAN）。
 */
@RestController
@RequestMapping("/api/admin/books")
@Validated
@RequireRole("LIBRARIAN")
public class AdminBookController {

	private final BookService bookService;

	public AdminBookController(BookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping
	public ApiResponse<IPage<BookVO>> list(
			@RequestParam(required = false) @Size(max = 100, message = "关键字长度不能超过 100") String keyword,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) @Min(value = 0, message = "状态只能为 0 或 1")
			@Max(value = 1, message = "状态只能为 0 或 1") Integer status,
			@RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为 1") Integer page,
			@RequestParam(defaultValue = "10") @Min(value = 1, message = "每页条数最小为 1")
			@Max(value = 50, message = "每页条数最大为 50") Integer size) {
		return ApiResponse.ok(bookService.pageAdmin(keyword, categoryId, status, page, size));
	}

	@PostMapping
	public ApiResponse<BookVO> create(@Valid @RequestBody BookSaveDTO dto) {
		return ApiResponse.ok(bookService.create(dto));
	}

	@PutMapping("/{id}")
	public ApiResponse<BookVO> update(@PathVariable Long id, @Valid @RequestBody BookSaveDTO dto) {
		return ApiResponse.ok(bookService.update(id, dto));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable Long id) {
		bookService.delete(id);
		return ApiResponse.ok();
	}

	@PutMapping("/{id}/status")
	public ApiResponse<BookVO> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusDTO dto) {
		return ApiResponse.ok(bookService.updateStatus(id, dto.getStatus()));
	}

}
