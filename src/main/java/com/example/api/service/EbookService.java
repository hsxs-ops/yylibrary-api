package com.example.api.service;

import java.util.List;

import com.example.api.vo.EbookChapterVO;
import com.example.api.vo.EbookDetailVO;
import com.example.api.vo.EbookSummaryVO;

/**
 * 电子书服务：公开列表 / 详情目录 / 单章正文。
 */
public interface EbookService {

	List<EbookSummaryVO> listPublic(String keyword, String language);

	EbookDetailVO getDetail(Long bookId);

	EbookChapterVO getChapter(Long bookId, int index);

}
