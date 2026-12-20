package com.example.api.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.api.common.RoleConstants;
import com.example.api.entity.SysUser;
import com.example.api.mapper.BookCategoryMapper;
import com.example.api.mapper.BookMapper;
import com.example.api.mapper.BorrowRecordMapper;
import com.example.api.mapper.SysUserMapper;
import com.example.api.service.StatsService;
import com.example.api.vo.CategoryStatsVO;
import com.example.api.vo.HotBookVO;
import com.example.api.vo.StatsOverviewVO;
import org.springframework.stereotype.Service;

/**
 * 统计服务实现。
 */
@Service
public class StatsServiceImpl implements StatsService {

	private final BookMapper bookMapper;

	private final BookCategoryMapper categoryMapper;

	private final BorrowRecordMapper borrowRecordMapper;

	private final SysUserMapper sysUserMapper;

	public StatsServiceImpl(BookMapper bookMapper, BookCategoryMapper categoryMapper,
			BorrowRecordMapper borrowRecordMapper, SysUserMapper sysUserMapper) {
		this.bookMapper = bookMapper;
		this.categoryMapper = categoryMapper;
		this.borrowRecordMapper = borrowRecordMapper;
		this.sysUserMapper = sysUserMapper;
	}

	@Override
	public StatsOverviewVO overview() {
		StatsOverviewVO vo = bookMapper.selectStockOverview();
		if (vo == null) {
			vo = new StatsOverviewVO();
		}
		if (vo.getBookTitleCount() == null) {
			vo.setBookTitleCount(0L);
		}
		if (vo.getTotalStock() == null) {
			vo.setTotalStock(0L);
		}
		if (vo.getAvailableStock() == null) {
			vo.setAvailableStock(0L);
		}
		long readerCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getRole, RoleConstants.READER));
		vo.setReaderCount(readerCount);
		vo.setBorrowingCount(borrowRecordMapper.countAllActive());
		vo.setOverdueCount(borrowRecordMapper.countAllOverdue(LocalDateTime.now().withNano(0)));
		return vo;
	}

	@Override
	public List<CategoryStatsVO> categoryStats() {
		return categoryMapper.selectCategoryStats();
	}

	@Override
	public List<HotBookVO> hotBooks() {
		return borrowRecordMapper.selectHotBooks();
	}

}
