package com.example.api.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.dto.CategorySaveDTO;
import com.example.api.entity.Book;
import com.example.api.entity.BookCategory;
import com.example.api.mapper.BookCategoryMapper;
import com.example.api.mapper.BookMapper;
import com.example.api.service.CategoryService;
import com.example.api.vo.CategoryVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 图书分类服务实现。
 */
@Service
public class CategoryServiceImpl implements CategoryService {

	private final BookCategoryMapper categoryMapper;

	private final BookMapper bookMapper;

	public CategoryServiceImpl(BookCategoryMapper categoryMapper, BookMapper bookMapper) {
		this.categoryMapper = categoryMapper;
		this.bookMapper = bookMapper;
	}

	@Override
	public List<CategoryVO> list() {
		List<BookCategory> categories = categoryMapper.selectList(new LambdaQueryWrapper<BookCategory>()
				.orderByAsc(BookCategory::getSort)
				.orderByAsc(BookCategory::getId));
		return categories.stream().map(this::toVO).toList();
	}

	@Override
	public CategoryVO create(CategorySaveDTO dto) {
		String name = dto.getName().trim();
		if (countByName(name, null) > 0) {
			throw new BusinessException(ErrorCode.CATEGORY_NAME_EXISTS);
		}
		BookCategory category = new BookCategory();
		category.setName(name);
		category.setSort(dto.getSort() == null ? 0 : dto.getSort());
		category.setRemark(normalize(dto.getRemark()));
		try {
			categoryMapper.insert(category);
		} catch (DuplicateKeyException ex) {
			throw new BusinessException(ErrorCode.CATEGORY_NAME_EXISTS);
		}
		return toVO(categoryMapper.selectById(category.getId()));
	}

	@Override
	public CategoryVO update(Long id, CategorySaveDTO dto) {
		BookCategory existing = categoryMapper.selectById(id);
		if (existing == null) {
			throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
		}
		String name = dto.getName().trim();
		if (countByName(name, id) > 0) {
			throw new BusinessException(ErrorCode.CATEGORY_NAME_EXISTS);
		}
		try {
			categoryMapper.update(null, new LambdaUpdateWrapper<BookCategory>()
					.eq(BookCategory::getId, id)
					.set(BookCategory::getName, name)
					.set(BookCategory::getSort, dto.getSort() == null ? 0 : dto.getSort())
					.set(BookCategory::getRemark, normalize(dto.getRemark())));
		} catch (DuplicateKeyException ex) {
			throw new BusinessException(ErrorCode.CATEGORY_NAME_EXISTS);
		}
		return toVO(categoryMapper.selectById(id));
	}

	@Override
	public void delete(Long id) {
		BookCategory existing = categoryMapper.selectById(id);
		if (existing == null) {
			throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
		}
		long bookCount = bookMapper.selectCount(new LambdaQueryWrapper<Book>().eq(Book::getCategoryId, id));
		if (bookCount > 0) {
			throw new BusinessException(ErrorCode.CATEGORY_HAS_BOOKS);
		}
		try {
			categoryMapper.deleteById(id);
		} catch (DataIntegrityViolationException ex) {
			throw new BusinessException(ErrorCode.CATEGORY_HAS_BOOKS);
		}
	}

	private long countByName(String name, Long excludeId) {
		LambdaQueryWrapper<BookCategory> wrapper = new LambdaQueryWrapper<BookCategory>()
				.eq(BookCategory::getName, name);
		if (excludeId != null) {
			wrapper.ne(BookCategory::getId, excludeId);
		}
		return categoryMapper.selectCount(wrapper);
	}

	private CategoryVO toVO(BookCategory category) {
		CategoryVO vo = new CategoryVO();
		vo.setId(category.getId());
		vo.setName(category.getName());
		vo.setSort(category.getSort());
		vo.setRemark(category.getRemark());
		vo.setCreateTime(category.getCreateTime());
		return vo;
	}

	private static String normalize(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

}
