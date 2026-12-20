package com.example.api.service;

import java.util.List;

import com.example.api.vo.CategoryStatsVO;
import com.example.api.vo.HotBookVO;
import com.example.api.vo.StatsOverviewVO;

/**
 * 统计服务。
 */
public interface StatsService {

	StatsOverviewVO overview();

	List<CategoryStatsVO> categoryStats();

	List<HotBookVO> hotBooks();

}
