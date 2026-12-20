package com.example.api.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.common.ApiResponse;
import com.example.api.service.BookService;
import com.example.api.vo.BookVO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公开图书接口（/api/books）。
 */
@RestController
@RequestMapping("/api/books")
@Validated
public class BookController {

	private final BookService bookService;

	public BookController(BookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping
	public ApiResponse<IPage<BookVO>> list(
			@RequestParam(required = false) @Size(max = 100, message = "关键字长度不能超过 100") String keyword,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为 1") Integer page,
			@RequestParam(defaultValue = "10") @Min(value = 1, message = "每页条数最小为 1")
			@Max(value = 50, message = "每页条数最大为 50") Integer size) {
		return ApiResponse.ok(bookService.pagePublic(keyword, categoryId, page, size));
	}

	@GetMapping("/{id}")
	public ApiResponse<BookVO> detail(@PathVariable Long id) {
		return ApiResponse.ok(bookService.getPublicDetail(id));
	}

}
