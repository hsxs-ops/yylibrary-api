package com.example.api.controller;

import java.util.List;

import com.example.api.common.ApiResponse;
import com.example.api.service.EbookService;
import com.example.api.vo.EbookChapterVO;
import com.example.api.vo.EbookDetailVO;
import com.example.api.vo.EbookSummaryVO;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公开电子书接口（/api/ebooks，无需登录）。
 */
@RestController
@RequestMapping("/api/ebooks")
@Validated
public class EbookController {

	private final EbookService ebookService;

	public EbookController(EbookService ebookService) {
		this.ebookService = ebookService;
	}

	@GetMapping
	public ApiResponse<List<EbookSummaryVO>> list(
			@RequestParam(required = false) @Size(max = 100, message = "关键字长度不能超过 100") String keyword,
			@RequestParam(required = false) String language) {
		return ApiResponse.ok(ebookService.listPublic(keyword, language));
	}

	@GetMapping("/{bookId}")
	public ApiResponse<EbookDetailVO> detail(@PathVariable Long bookId) {
		return ApiResponse.ok(ebookService.getDetail(bookId));
	}

	@GetMapping("/{bookId}/chapters/{index}")
	public ApiResponse<EbookChapterVO> chapter(@PathVariable Long bookId,
			@PathVariable @Min(value = 0, message = "章节序号不能为负数") Integer index) {
		return ApiResponse.ok(ebookService.getChapter(bookId, index));
	}

}
