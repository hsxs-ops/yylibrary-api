package com.example.api.controller.admin;

import com.example.api.common.ApiResponse;
import com.example.api.dto.CategorySaveDTO;
import com.example.api.security.RequireRole;
import com.example.api.service.CategoryService;
import com.example.api.vo.CategoryVO;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端分类接口（/api/admin/categories，仅 LIBRARIAN）。
 */
@RestController
@RequestMapping("/api/admin/categories")
@Validated
@RequireRole("LIBRARIAN")
public class AdminCategoryController {

	private final CategoryService categoryService;

	public AdminCategoryController(CategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@PostMapping
	public ApiResponse<CategoryVO> create(@Valid @RequestBody CategorySaveDTO dto) {
		return ApiResponse.ok(categoryService.create(dto));
	}

	@PutMapping("/{id}")
	public ApiResponse<CategoryVO> update(@PathVariable Long id, @Valid @RequestBody CategorySaveDTO dto) {
		return ApiResponse.ok(categoryService.update(id, dto));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable Long id) {
		categoryService.delete(id);
		return ApiResponse.ok();
	}

}
