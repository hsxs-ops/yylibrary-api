package com.example.api.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.dto.BookSaveDTO;
import com.example.api.vo.BookVO;

/**
 * 图书服务：公开查询 / 管理端 CRUD 与上下架。
 */
public interface BookService {

	IPage<BookVO> pagePublic(String keyword, Long categoryId, int page, int size);

	BookVO getPublicDetail(Long id);

	IPage<BookVO> pageAdmin(String keyword, Long categoryId, Integer status, int page, int size);

	BookVO create(BookSaveDTO dto);

	BookVO update(Long id, BookSaveDTO dto);

	void delete(Long id);

	BookVO updateStatus(Long id, Integer status);

}
