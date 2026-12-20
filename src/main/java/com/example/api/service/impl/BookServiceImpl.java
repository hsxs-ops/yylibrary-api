package com.example.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.dto.BookSaveDTO;
import com.example.api.entity.Book;
import com.example.api.mapper.BookCategoryMapper;
import com.example.api.mapper.BookMapper;
import com.example.api.mapper.BorrowRecordMapper;
import com.example.api.service.BookService;
import com.example.api.vo.BookVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 图书服务实现。
 */
@Service
public class BookServiceImpl implements BookService {

	private final BookMapper bookMapper;

	private final BookCategoryMapper categoryMapper;

	private final BorrowRecordMapper borrowRecordMapper;

	public BookServiceImpl(BookMapper bookMapper, BookCategoryMapper categoryMapper,
			BorrowRecordMapper borrowRecordMapper) {
		this.bookMapper = bookMapper;
		this.categoryMapper = categoryMapper;
		this.borrowRecordMapper = borrowRecordMapper;
	}

	@Override
	public IPage<BookVO> pagePublic(String keyword, Long categoryId, int page, int size) {
		return bookMapper.selectBookPage(new Page<>(page, size), normalize(keyword), categoryId, 1);
	}

	@Override
	public BookVO getPublicDetail(Long id) {
		BookVO vo = bookMapper.selectBookVoById(id);
		if (vo == null || vo.getStatus() == null || vo.getStatus() != 1) {
			throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
		}
		return vo;
	}

	@Override
	public IPage<BookVO> pageAdmin(String keyword, Long categoryId, Integer status, int page, int size) {
		return bookMapper.selectBookPage(new Page<>(page, size), normalize(keyword), categoryId, status);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BookVO create(BookSaveDTO dto) {
		String isbn = dto.getIsbn().trim();
		if (countByIsbn(isbn, null) > 0) {
			throw new BusinessException(ErrorCode.ISBN_EXISTS);
		}
		requireCategory(dto.getCategoryId());
		Book book = new Book();
		book.setIsbn(isbn);
		book.setTitle(dto.getTitle().trim());
		book.setAuthor(normalize(dto.getAuthor()));
		book.setPublisher(normalize(dto.getPublisher()));
		book.setPublishDate(dto.getPublishDate());
		book.setCategoryId(dto.getCategoryId());
		book.setCoverUrl(normalize(dto.getCoverUrl()));
		book.setPrice(dto.getPrice());
		book.setLocation(normalize(dto.getLocation()));
		book.setSummary(normalize(dto.getSummary()));
		book.setTotalStock(dto.getTotalStock());
		book.setAvailableStock(dto.getTotalStock());
		book.setStatus(1);
		try {
			bookMapper.insert(book);
		} catch (DuplicateKeyException ex) {
			throw new BusinessException(ErrorCode.ISBN_EXISTS);
		}
		return bookMapper.selectBookVoById(book.getId());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BookVO update(Long id, BookSaveDTO dto) {
		Book existing = bookMapper.selectById(id);
		if (existing == null) {
			throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
		}
		String isbn = dto.getIsbn().trim();
		if (countByIsbn(isbn, id) > 0) {
			throw new BusinessException(ErrorCode.ISBN_EXISTS);
		}
		requireCategory(dto.getCategoryId());
		long borrowed = borrowRecordMapper.countActiveByBook(id);
		if (dto.getTotalStock() < borrowed) {
			throw new BusinessException(ErrorCode.STOCK_BELOW_BORROWED);
		}
		int availableStock = (int) (dto.getTotalStock() - borrowed);
		try {
			bookMapper.update(null, new LambdaUpdateWrapper<Book>()
					.eq(Book::getId, id)
					.set(Book::getIsbn, isbn)
					.set(Book::getTitle, dto.getTitle().trim())
					.set(Book::getAuthor, normalize(dto.getAuthor()))
					.set(Book::getPublisher, normalize(dto.getPublisher()))
					.set(Book::getPublishDate, dto.getPublishDate())
					.set(Book::getCategoryId, dto.getCategoryId())
					.set(Book::getCoverUrl, normalize(dto.getCoverUrl()))
					.set(Book::getPrice, dto.getPrice())
					.set(Book::getLocation, normalize(dto.getLocation()))
					.set(Book::getSummary, normalize(dto.getSummary()))
					.set(Book::getTotalStock, dto.getTotalStock())
					.set(Book::getAvailableStock, availableStock));
		} catch (DuplicateKeyException ex) {
			throw new BusinessException(ErrorCode.ISBN_EXISTS);
		}
		return bookMapper.selectBookVoById(id);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) {
		Book existing = bookMapper.selectById(id);
		if (existing == null) {
			throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
		}
		if (borrowRecordMapper.countAllByBook(id) > 0) {
			throw new BusinessException(ErrorCode.BOOK_HAS_ACTIVE_BORROW);
		}
		try {
			bookMapper.deleteById(id);
		} catch (DataIntegrityViolationException ex) {
			throw new BusinessException(ErrorCode.BOOK_HAS_ACTIVE_BORROW);
		}
	}

	@Override
	public BookVO updateStatus(Long id, Integer status) {
		Book existing = bookMapper.selectById(id);
		if (existing == null) {
			throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
		}
		bookMapper.update(null, new LambdaUpdateWrapper<Book>()
				.eq(Book::getId, id)
				.set(Book::getStatus, status));
		return bookMapper.selectBookVoById(id);
	}

	private void requireCategory(Long categoryId) {
		if (categoryMapper.selectById(categoryId) == null) {
			throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
		}
	}

	private long countByIsbn(String isbn, Long excludeId) {
		LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<Book>().eq(Book::getIsbn, isbn);
		if (excludeId != null) {
			wrapper.ne(Book::getId, excludeId);
		}
		return bookMapper.selectCount(wrapper);
	}

	private static String normalize(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

}
