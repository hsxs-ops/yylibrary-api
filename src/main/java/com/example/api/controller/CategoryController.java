package com.example.api.controller;

import java.util.List;

import com.example.api.common.ApiResponse;
import com.example.api.service.CategoryService;
import com.example.api.vo.CategoryVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公开分类接口（/api/categories）。
 */
@RestController
@RequestMapping("/api/categories")
@Validated
public class CategoryController {

	private final CategoryService categoryService;

	public CategoryController(CategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@GetMapping
	public ApiResponse<List<CategoryVO>> list() {
		return ApiResponse.ok(categoryService.list());
	}

}
