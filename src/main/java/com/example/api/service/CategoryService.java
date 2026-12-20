package com.example.api.service;

import java.util.List;

import com.example.api.dto.CategorySaveDTO;
import com.example.api.vo.CategoryVO;

/**
 * 图书分类服务。
 */
public interface CategoryService {

	List<CategoryVO> list();

	CategoryVO create(CategorySaveDTO dto);

	CategoryVO update(Long id, CategorySaveDTO dto);

	void delete(Long id);

}
