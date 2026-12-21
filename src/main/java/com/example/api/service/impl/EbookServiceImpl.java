package com.example.api.service.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.config.R2Properties;
import com.example.api.mapper.EbookMapper;
import com.example.api.service.EbookService;
import com.example.api.service.R2StorageService;
import com.example.api.vo.ChapterItemVO;
import com.example.api.vo.EbookChapterVO;
import com.example.api.vo.EbookDetailVO;
import com.example.api.vo.EbookSummaryVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 电子书服务实现。
 * <p>
 * 正文 JSON 存于 R2，按需下载并解析；为适配低内存（-Xmx256m）仅缓存最近访问的 6 本书，
 * 缓存使用 synchronized 访问顺序 LinkedHashMap 实现 LRU。日志只记录 bookId / key，不记录正文内容。
 */
@Service
public class EbookServiceImpl implements EbookService {

	private static final Logger log = LoggerFactory.getLogger(EbookServiceImpl.class);

	/** LRU 缓存上限（本数） */
	private static final int MAX_CACHED_BOOKS = 6;

	private final EbookMapper ebookMapper;

	private final R2StorageService r2StorageService;

	private final R2Properties r2Properties;

	private final ObjectMapper objectMapper = new ObjectMapper();

	private final Map<Long, EpubContent> contentCache = new LinkedHashMap<>(16, 0.75f, true);

	public EbookServiceImpl(EbookMapper ebookMapper, R2StorageService r2StorageService, R2Properties r2Properties) {
		this.ebookMapper = ebookMapper;
		this.r2StorageService = r2StorageService;
		this.r2Properties = r2Properties;
	}

	@Override
	public List<EbookSummaryVO> listPublic(String keyword, String language) {
		List<EbookSummaryVO> list = ebookMapper.selectPublicList(normalize(keyword), normalize(language));
		for (EbookSummaryVO vo : list) {
			vo.setEpubUrl(resolveEpubUrl(vo.getEpubKey()));
		}
		return list;
	}

	@Override
	public EbookDetailVO getDetail(Long bookId) {
		EbookDetailVO detail = ebookMapper.selectDetailByBookId(bookId);
		if (detail == null) {
			throw new BusinessException(ErrorCode.EBOOK_NOT_FOUND);
		}
		detail.setEpubUrl(resolveEpubUrl(detail.getEpubKey()));
		EpubContent content = loadContent(bookId, detail.getContentKey());
		List<ChapterItemVO> chapters = new ArrayList<>(content.chapters.size());
		for (int i = 0; i < content.chapters.size(); i++) {
			Chapter chapter = content.chapters.get(i);
			ChapterItemVO item = new ChapterItemVO();
			item.setIndex(i);
			item.setTitle(chapter.title == null ? "" : chapter.title);
			chapters.add(item);
		}
		detail.setChapters(chapters);
		return detail;
	}

	@Override
	public EbookChapterVO getChapter(Long bookId, int index) {
		EbookDetailVO detail = ebookMapper.selectDetailByBookId(bookId);
		if (detail == null) {
			throw new BusinessException(ErrorCode.EBOOK_NOT_FOUND);
		}
		if (index < 0 || (detail.getChapterCount() != null && detail.getChapterCount() > 0
				&& index >= detail.getChapterCount())) {
			throw contentUnavailable();
		}
		EpubContent content = loadContent(bookId, detail.getContentKey());
		if (index >= content.chapters.size()) {
			throw contentUnavailable();
		}
		Chapter chapter = content.chapters.get(index);
		EbookChapterVO vo = new EbookChapterVO();
		vo.setBookId(bookId);
		vo.setBookTitle(detail.getTitle());
		vo.setIndex(index);
		vo.setTitle(chapter.title == null ? "" : chapter.title);
		vo.setContentHtml(chapter.html == null ? "" : chapter.html);
		vo.setPrevIndex(index > 0 ? index - 1 : null);
		vo.setNextIndex(index + 1 < content.chapters.size() ? index + 1 : null);
		vo.setChapterCount(content.chapters.size());
		return vo;
	}

	/**
	 * 读取（并缓存）某本书的章节 JSON；下载失败、JSON 解析失败或章节为空时统一抛出 1023。
	 */
	private EpubContent loadContent(Long bookId, String contentKey) {
		EpubContent cached = cacheGet(bookId);
		if (cached != null) {
			return cached;
		}
		if (!StringUtils.hasText(contentKey)) {
			throw contentUnavailable();
		}
		String key = contentKey.trim();
		byte[] bytes;
		try {
			bytes = r2StorageService.download(key);
		} catch (BusinessException ex) {
			log.warn("Failed to download ebook content: bookId={}, key={}, code={}", bookId, key, ex.getCode());
			throw contentUnavailable();
		}
		if (bytes == null || bytes.length == 0) {
			throw contentUnavailable();
		}
		EpubContent content;
		try {
			content = objectMapper.readValue(bytes, EpubContent.class);
		} catch (IOException ex) {
			log.warn("Failed to parse ebook content JSON: bookId={}, key={}, error={}",
					bookId, key, ex.getClass().getSimpleName());
			throw contentUnavailable();
		}
		if (content == null || content.chapters == null || content.chapters.isEmpty()) {
			throw contentUnavailable();
		}
		cachePut(bookId, content);
		return content;
	}

	private EpubContent cacheGet(Long bookId) {
		synchronized (contentCache) {
			return contentCache.get(bookId);
		}
	}

	private void cachePut(Long bookId, EpubContent content) {
		synchronized (contentCache) {
			contentCache.put(bookId, content);
			Iterator<Long> iterator = contentCache.keySet().iterator();
			while (contentCache.size() > MAX_CACHED_BOOKS && iterator.hasNext()) {
				iterator.next();
				iterator.remove();
			}
		}
	}

	/**
	 * 拼接 EPUB 公开下载地址：publicBaseUrl（去尾斜杠）+ "/" + epubKey（去首斜杠）；base 为空时返回 key。
	 */
	private String resolveEpubUrl(String epubKey) {
		if (!StringUtils.hasText(epubKey)) {
			return epubKey;
		}
		String normalizedKey = epubKey.trim();
		while (normalizedKey.startsWith("/")) {
			normalizedKey = normalizedKey.substring(1);
		}
		String base = r2Properties.getPublicBaseUrl();
		if (!StringUtils.hasText(base)) {
			return normalizedKey;
		}
		String trimmedBase = base.trim();
		while (trimmedBase.endsWith("/")) {
			trimmedBase = trimmedBase.substring(0, trimmedBase.length() - 1);
		}
		return trimmedBase + "/" + normalizedKey;
	}

	private static BusinessException contentUnavailable() {
		return new BusinessException(ErrorCode.EBOOK_CONTENT_UNAVAILABLE);
	}

	private static String normalize(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	/** R2 章节 JSON 结构（仅映射所需字段，其余字段忽略） */
	@JsonIgnoreProperties(ignoreUnknown = true)
	static class EpubContent {

		public String code;

		public String title;

		public String author;

		public String language;

		public String genre;

		public Integer chapterCount;

		public Integer charCount;

		public List<Chapter> chapters;

	}

	/** 单章：index / title / html */
	@JsonIgnoreProperties(ignoreUnknown = true)
	static class Chapter {

		public Integer index;

		public String title;

		public String html;

	}

}
