package com.example.api.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.common.RoleConstants;
import com.example.api.dto.BorrowDTO;
import com.example.api.entity.Book;
import com.example.api.entity.BorrowRecord;
import com.example.api.mapper.BookMapper;
import com.example.api.mapper.BorrowRecordMapper;
import com.example.api.security.LoginUser;
import com.example.api.security.UserContext;
import com.example.api.service.BorrowService;
import com.example.api.vo.BorrowRecordVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 借阅服务实现：借书 / 续借 / 还书 / 分页查询（含逾期派生状态）。
 */
@Service
public class BorrowServiceImpl implements BorrowService {

	/** 借阅上限 */
	private static final int MAX_BORROW = 5;

	/** 借期（天） */
	private static final int BORROW_DAYS = 30;

	/** 续借延长（天） */
	private static final int RENEW_DAYS = 14;

	/** 每日罚金（元） */
	private static final BigDecimal DAILY_FINE = new BigDecimal("0.50");

	private static final String STATUS_BORROWED = "BORROWED";

	private static final String STATUS_RETURNED = "RETURNED";

	private static final String STATUS_OVERDUE = "OVERDUE";

	private final BorrowRecordMapper borrowRecordMapper;

	private final BookMapper bookMapper;

	public BorrowServiceImpl(BorrowRecordMapper borrowRecordMapper, BookMapper bookMapper) {
		this.borrowRecordMapper = borrowRecordMapper;
		this.bookMapper = bookMapper;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BorrowRecordVO borrow(BorrowDTO dto) {
		Long userId = UserContext.getUserId();
		LocalDateTime now = now();

		// ① 图书存在且上架
		Book book = bookMapper.selectById(dto.getBookId());
		if (book == null || book.getStatus() == null || book.getStatus() != 1) {
			throw new BusinessException(ErrorCode.BOOK_NOT_FOUND);
		}
		// ② 重复借阅
		if (borrowRecordMapper.countActiveByUserAndBook(userId, dto.getBookId()) > 0) {
			throw new BusinessException(ErrorCode.DUPLICATE_BORROW);
		}
		// ③ 借阅上限
		if (borrowRecordMapper.countActiveByUser(userId) >= MAX_BORROW) {
			throw new BusinessException(ErrorCode.BORROW_LIMIT_EXCEEDED);
		}
		// ④ 存在逾期未还
		if (borrowRecordMapper.countOverdueByUser(userId, now) > 0) {
			throw new BusinessException(ErrorCode.HAS_OVERDUE);
		}
		// ⑤ 条件扣减库存
		if (bookMapper.deductStock(dto.getBookId()) == 0) {
			throw new BusinessException(ErrorCode.STOCK_INSUFFICIENT);
		}
		// ⑥ 插入借阅记录
		BorrowRecord record = new BorrowRecord();
		record.setUserId(userId);
		record.setBookId(dto.getBookId());
		record.setBorrowDate(now);
		record.setDueDate(now.plusDays(BORROW_DAYS));
		record.setReturnDate(null);
		record.setStatus(STATUS_BORROWED);
		record.setRenewCount(0);
		record.setFine(new BigDecimal("0.00"));
		borrowRecordMapper.insert(record);
		// ⑦ 回查并返回 VO
		return loadVo(record.getId(), now);
	}

	@Override
	public IPage<BorrowRecordVO> pageMy(String status, int page, int size) {
		Long userId = UserContext.getUserId();
		LocalDateTime now = now();
		IPage<BorrowRecordVO> result = borrowRecordMapper.selectBorrowPage(new Page<>(page, size), userId,
				normalizeStatus(status), null, now);
		applyDerived(result.getRecords(), now);
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BorrowRecordVO renew(Long id) {
		BorrowRecord record = borrowRecordMapper.selectById(id);
		if (record == null) {
			throw new BusinessException(ErrorCode.BORROW_NOT_FOUND);
		}
		checkOwnership(record);
		LocalDateTime now = now();
		int renewCount = record.getRenewCount() == null ? 0 : record.getRenewCount();
		boolean renewable = STATUS_BORROWED.equals(record.getStatus())
				&& !record.getDueDate().isBefore(now)
				&& renewCount == 0;
		if (!renewable) {
			throw new BusinessException(ErrorCode.RENEW_NOT_ALLOWED);
		}
		borrowRecordMapper.update(null, new LambdaUpdateWrapper<BorrowRecord>()
				.eq(BorrowRecord::getId, id)
				.set(BorrowRecord::getDueDate, record.getDueDate().plusDays(RENEW_DAYS))
				.set(BorrowRecord::getRenewCount, renewCount + 1));
		return loadVo(id, now);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BorrowRecordVO returnBook(Long id) {
		return doReturn(id, true);
	}

	@Override
	public IPage<BorrowRecordVO> pageAdmin(String status, String keyword, int page, int size) {
		LocalDateTime now = now();
		String kw = normalize(keyword);
		IPage<BorrowRecordVO> result = borrowRecordMapper.selectBorrowPage(new Page<>(page, size), null,
				normalizeStatus(status), kw, now);
		applyDerived(result.getRecords(), now);
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public BorrowRecordVO adminReturn(Long id) {
		return doReturn(id, false);
	}

	private BorrowRecordVO doReturn(Long id, boolean checkOwner) {
		BorrowRecord record = borrowRecordMapper.selectById(id);
		if (record == null) {
			throw new BusinessException(ErrorCode.BORROW_NOT_FOUND);
		}
		if (checkOwner) {
			checkOwnership(record);
		}
		if (!STATUS_BORROWED.equals(record.getStatus())) {
			throw new BusinessException(ErrorCode.BORROW_STATE_INVALID);
		}
		LocalDateTime now = now();
		BigDecimal fine = calculateFine(record.getDueDate(), now);
		borrowRecordMapper.update(null, new LambdaUpdateWrapper<BorrowRecord>()
				.eq(BorrowRecord::getId, id)
				.eq(BorrowRecord::getStatus, STATUS_BORROWED)
				.set(BorrowRecord::getStatus, STATUS_RETURNED)
				.set(BorrowRecord::getReturnDate, now)
				.set(BorrowRecord::getFine, fine));
		bookMapper.restoreStock(record.getBookId());
		return loadVo(id, now);
	}

	/** 角色为 READER 时仅能操作本人记录；LIBRARIAN 不受归属限制 */
	private void checkOwnership(BorrowRecord record) {
		LoginUser current = UserContext.get();
		if (RoleConstants.READER.equals(current.role()) && !current.userId().equals(record.getUserId())) {
			throw new BusinessException(ErrorCode.BORROW_NOT_OWNED);
		}
	}

	/** 罚金：0.5 元/天，不足一天按一天 */
	static BigDecimal calculateFine(LocalDateTime dueDate, LocalDateTime returnDate) {
		long lateSec = Duration.between(dueDate, returnDate).getSeconds();
		long days = lateSec <= 0 ? 0 : (lateSec + 86399) / 86400;
		return BigDecimal.valueOf(days).multiply(DAILY_FINE).setScale(2, RoundingMode.HALF_UP);
	}

	private BorrowRecordVO loadVo(Long id, LocalDateTime now) {
		BorrowRecordVO vo = borrowRecordMapper.selectBorrowVoById(id);
		applyDerived(List.of(vo), now);
		return vo;
	}

	/** 读出装配：派生 status（OVERDUE）与 overdueDays；fine 保持库值并固定两位小数 */
	private void applyDerived(List<BorrowRecordVO> records, LocalDateTime now) {
		if (records == null) {
			return;
		}
		for (BorrowRecordVO vo : records) {
			if (vo == null) {
				continue;
			}
			int overdueDays = 0;
			if (STATUS_BORROWED.equals(vo.getStatus())) {
				if (vo.getDueDate() != null && vo.getDueDate().isBefore(now)) {
					vo.setStatus(STATUS_OVERDUE);
					overdueDays = ceilDays(Duration.between(vo.getDueDate(), now).getSeconds());
				}
			} else if (STATUS_RETURNED.equals(vo.getStatus())) {
				if (vo.getDueDate() != null && vo.getReturnDate() != null
						&& vo.getReturnDate().isAfter(vo.getDueDate())) {
					overdueDays = ceilDays(Duration.between(vo.getDueDate(), vo.getReturnDate()).getSeconds());
				}
			}
			vo.setOverdueDays(overdueDays);
			if (vo.getFine() == null) {
				vo.setFine(new BigDecimal("0.00"));
			} else {
				vo.setFine(vo.getFine().setScale(2, RoundingMode.HALF_UP));
			}
		}
	}

	private static int ceilDays(long seconds) {
		if (seconds <= 0) {
			return 0;
		}
		return (int) ((seconds + 86399) / 86400);
	}

	/** status 筛选值仅允许 BORROWED / RETURNED / OVERDUE（大小写敏感）；空视为不过滤 */
	private static String normalizeStatus(String status) {
		if (status == null || status.isEmpty()) {
			return null;
		}
		if (STATUS_BORROWED.equals(status) || STATUS_RETURNED.equals(status) || STATUS_OVERDUE.equals(status)) {
			return status;
		}
		throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "status 参数不合法");
	}

	private static String normalize(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private static LocalDateTime now() {
		return LocalDateTime.now().withNano(0);
	}

}
