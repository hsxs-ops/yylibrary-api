package com.example.api.controller.admin;

import java.util.List;

import com.example.api.common.ApiResponse;
import com.example.api.security.RequireRole;
import com.example.api.service.StatsService;
import com.example.api.vo.CategoryStatsVO;
import com.example.api.vo.HotBookVO;
import com.example.api.vo.StatsOverviewVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端统计接口（/api/admin/stats，仅 LIBRARIAN）。
 */
@RestController
@RequestMapping("/api/admin/stats")
@Validated
@RequireRole("LIBRARIAN")
public class AdminStatsController {

	private final StatsService statsService;

	public AdminStatsController(StatsService statsService) {
		this.statsService = statsService;
	}

	@GetMapping("/overview")
	public ApiResponse<StatsOverviewVO> overview() {
		return ApiResponse.ok(statsService.overview());
	}

	@GetMapping("/category")
	public ApiResponse<List<CategoryStatsVO>> categoryStats() {
		return ApiResponse.ok(statsService.categoryStats());
	}

	@GetMapping("/hot")
	public ApiResponse<List<HotBookVO>> hotBooks() {
		return ApiResponse.ok(statsService.hotBooks());
	}

}
