package com.example.api.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.config.R2Properties;
import com.example.api.mapper.EbookMapper;
import com.example.api.service.R2StorageService;
import com.example.api.vo.EbookChapterVO;
import com.example.api.vo.EbookDetailVO;
import com.example.api.vo.EbookSummaryVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * EbookServiceImpl 单元测试（Mockito），不依赖 Spring 上下文、数据库与真实 R2。
 */
class EbookServiceImplTest {

	private static final String PUBLIC_BASE_URL = "https://pub.example.com/";

	private static final String EPUB_KEY = "ebooks/epub/hlm.epub";

	private static final String CONTENT_KEY = "ebooks/content/hlm.json";

	private final EbookMapper ebookMapper = mock(EbookMapper.class);

	private final R2StorageService r2StorageService = mock(R2StorageService.class);

	private final R2Properties r2Properties = new R2Properties();

	private EbookServiceImpl ebookService;

	@BeforeEach
	void setUp() {
		r2Properties.setPublicBaseUrl(PUBLIC_BASE_URL);
		ebookService = new EbookServiceImpl(ebookMapper, r2StorageService, r2Properties);
	}

	@Test
	void listPublicMapsRowsAndResolvesEpubUrl() {
		EbookSummaryVO row = summaryRow();
		when(ebookMapper.selectPublicList("西游", "zh")).thenReturn(List.of(row));

		List<EbookSummaryVO> result = ebookService.listPublic(" 西游 ", " zh ");

		assertEquals(1, result.size());
		EbookSummaryVO vo = result.get(0);
		assertEquals(Long.valueOf(62L), vo.getBookId());
		assertEquals("pg23962_xi-you-ji", vo.getEbookCode());
		assertEquals("西游记", vo.getTitle());
		assertEquals("吴承恩", vo.getAuthor());
		assertEquals("文学", vo.getCategoryName());
		assertEquals("zh", vo.getLanguage());
		assertEquals("长篇小说（神魔）", vo.getGenre());
		assertEquals(Integer.valueOf(99), vo.getChapterCount());
		assertEquals(Integer.valueOf(1), vo.getStatus());
		assertEquals("https://pub.example.com/ebooks/epub/pg23962_xi-you-ji.epub", vo.getEpubUrl());
		verify(ebookMapper).selectPublicList("西游", "zh");
		verifyNoInteractions(r2StorageService);
	}

	@Test
	void listPublicReturnsKeyWhenBaseUrlBlank() {
		r2Properties.setPublicBaseUrl("  ");
		EbookSummaryVO row = summaryRow();
		row.setEpubKey("/ebooks/epub/pg23962_xi-you-ji.epub");
		when(ebookMapper.selectPublicList(null, null)).thenReturn(new ArrayList<>(List.of(row)));

		List<EbookSummaryVO> result = ebookService.listPublic("   ", "");

		assertEquals("ebooks/epub/pg23962_xi-you-ji.epub", result.get(0).getEpubUrl());
		verify(ebookMapper).selectPublicList(null, null);
	}

	@Test
	void getDetailThrowsNotFoundWhenAbsent() {
		when(ebookMapper.selectDetailByBookId(99L)).thenReturn(null);

		BusinessException ex = assertThrows(BusinessException.class, () -> ebookService.getDetail(99L));

		assertEquals(ErrorCode.EBOOK_NOT_FOUND.getCode(), ex.getCode());
		assertEquals(ErrorCode.EBOOK_NOT_FOUND.getMessage(), ex.getMessage());
		verifyNoInteractions(r2StorageService);
	}

	@Test
	void getDetailReturnsEpubUrlAndChapterTocAndCachesContent() {
		when(ebookMapper.selectDetailByBookId(61L)).thenReturn(detailRow(61L, "hlm"));
		when(r2StorageService.download(CONTENT_KEY)).thenReturn(contentJson());

		EbookDetailVO detail = ebookService.getDetail(61L);

		assertEquals(Long.valueOf(61L), detail.getBookId());
		assertEquals("红楼梦", detail.getTitle());
		assertEquals("https://pub.example.com/ebooks/epub/hlm.epub", detail.getEpubUrl());
		assertEquals(2, detail.getChapters().size());
		assertEquals(Integer.valueOf(0), detail.getChapters().get(0).getIndex());
		assertEquals("第一回 甄士隐梦幻识通灵", detail.getChapters().get(0).getTitle());
		assertEquals(Integer.valueOf(1), detail.getChapters().get(1).getIndex());
		assertEquals("第二回", detail.getChapters().get(1).getTitle());

		// 第二次读取命中 LRU 缓存，不再访问 R2
		EbookDetailVO second = ebookService.getDetail(61L);
		assertEquals(2, second.getChapters().size());
		verify(r2StorageService, times(1)).download(CONTENT_KEY);
	}

	@Test
	void getDetailThrowsContentUnavailableWhenDownloadFails() {
		when(ebookMapper.selectDetailByBookId(61L)).thenReturn(detailRow(61L, "hlm"));
		when(r2StorageService.download(CONTENT_KEY))
				.thenThrow(new BusinessException(ErrorCode.EBOOK_CONTENT_UNAVAILABLE));

		BusinessException ex = assertThrows(BusinessException.class, () -> ebookService.getDetail(61L));

		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getCode(), ex.getCode());
		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getMessage(), ex.getMessage());
	}

	@Test
	void getChapterThrowsNotFoundWhenBookAbsent() {
		when(ebookMapper.selectDetailByBookId(99L)).thenReturn(null);

		BusinessException ex = assertThrows(BusinessException.class, () -> ebookService.getChapter(99L, 0));

		assertEquals(ErrorCode.EBOOK_NOT_FOUND.getCode(), ex.getCode());
		assertEquals(ErrorCode.EBOOK_NOT_FOUND.getMessage(), ex.getMessage());
		verifyNoInteractions(r2StorageService);
	}

	@Test
	void getChapterThrowsContentUnavailableWhenR2DownloadFails() {
		when(ebookMapper.selectDetailByBookId(61L)).thenReturn(detailRow(61L, "hlm"));
		// R2 未配置时 download 抛 500，服务层统一归一化为 1023
		when(r2StorageService.download(CONTENT_KEY))
				.thenThrow(new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "对象存储未配置"));

		BusinessException ex = assertThrows(BusinessException.class, () -> ebookService.getChapter(61L, 0));

		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getCode(), ex.getCode());
		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getMessage(), ex.getMessage());
	}

	@Test
	void getChapterThrowsContentUnavailableWhenContentJsonInvalid() {
		when(ebookMapper.selectDetailByBookId(61L)).thenReturn(detailRow(61L, "hlm"));
		when(r2StorageService.download(CONTENT_KEY)).thenReturn("not-json".getBytes(StandardCharsets.UTF_8));

		BusinessException ex = assertThrows(BusinessException.class, () -> ebookService.getChapter(61L, 0));

		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getCode(), ex.getCode());
	}

	@Test
	void getChapterThrowsContentUnavailableWhenIndexOutOfRange() {
		when(ebookMapper.selectDetailByBookId(61L)).thenReturn(detailRow(61L, "hlm"));

		// 数据库章数已可判断越界：不访问 R2
		BusinessException ex = assertThrows(BusinessException.class, () -> ebookService.getChapter(61L, 2));

		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getCode(), ex.getCode());
		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getMessage(), ex.getMessage());
		verify(r2StorageService, never()).download(anyString());
	}

	@Test
	void getChapterThrowsContentUnavailableWhenIndexBeyondContentChapters() {
		EbookDetailVO row = detailRow(61L, "hlm");
		row.setChapterCount(null);
		when(ebookMapper.selectDetailByBookId(61L)).thenReturn(row);
		when(r2StorageService.download(CONTENT_KEY)).thenReturn(contentJson());

		BusinessException ex = assertThrows(BusinessException.class, () -> ebookService.getChapter(61L, 5));

		assertEquals(ErrorCode.EBOOK_CONTENT_UNAVAILABLE.getCode(), ex.getCode());
	}

	@Test
	void getChapterReturnsChapterWithPrevAndNextIndex() {
		when(ebookMapper.selectDetailByBookId(61L)).thenReturn(detailRow(61L, "hlm"));
		when(r2StorageService.download(CONTENT_KEY)).thenReturn(contentJson());

		EbookChapterVO first = ebookService.getChapter(61L, 0);

		assertEquals(Long.valueOf(61L), first.getBookId());
		assertEquals("红楼梦", first.getBookTitle());
		assertEquals(Integer.valueOf(0), first.getIndex());
		assertEquals("第一回 甄士隐梦幻识通灵", first.getTitle());
		assertEquals("<p>one</p>", first.getContentHtml());
		assertNull(first.getPrevIndex());
		assertEquals(Integer.valueOf(1), first.getNextIndex());
		assertEquals(Integer.valueOf(2), first.getChapterCount());

		EbookChapterVO second = ebookService.getChapter(61L, 1);

		assertEquals(Integer.valueOf(1), second.getIndex());
		assertEquals("第二回", second.getTitle());
		assertEquals("<p>two</p>", second.getContentHtml());
		assertEquals(Integer.valueOf(0), second.getPrevIndex());
		assertNull(second.getNextIndex());
		assertEquals(Integer.valueOf(2), second.getChapterCount());
		// 同一本书只下载解析一次（LRU 缓存）
		verify(r2StorageService, times(1)).download(CONTENT_KEY);
	}

	@Test
	void contentCacheIsBoundedToSixBooksWithLruEviction() {
		when(ebookMapper.selectDetailByBookId(anyLong())).thenAnswer(invocation -> {
			Long id = invocation.getArgument(0);
			return detailRow(id, "book" + id);
		});
		when(r2StorageService.download(anyString())).thenReturn(contentJson());

		for (long id = 1; id <= 6; id++) {
			assertEquals(2, ebookService.getDetail(id).getChapters().size());
		}
		// 重新访问 1，使其成为最近使用；随后访问 7，淘汰最久未使用的 2
		assertEquals(2, ebookService.getDetail(1L).getChapters().size());
		assertEquals(2, ebookService.getDetail(7L).getChapters().size());

		ebookService.getDetail(1L);
		verify(r2StorageService, times(1)).download("ebooks/content/book1.json");

		ebookService.getDetail(2L);
		verify(r2StorageService, times(2)).download("ebooks/content/book2.json");
	}

	private static EbookSummaryVO summaryRow() {
		EbookSummaryVO vo = new EbookSummaryVO();
		vo.setBookId(62L);
		vo.setEbookCode("pg23962_xi-you-ji");
		vo.setTitle("西游记");
		vo.setAuthor("吴承恩");
		vo.setCategoryId(1L);
		vo.setCategoryName("文学");
		vo.setLanguage("zh");
		vo.setGenre("长篇小说（神魔）");
		vo.setChapterCount(99);
		vo.setCharCount(629797);
		vo.setFileSize(1147790L);
		vo.setCoverUrl(null);
		vo.setSummary("简介");
		vo.setEpubKey("ebooks/epub/pg23962_xi-you-ji.epub");
		vo.setStatus(1);
		return vo;
	}

	private static EbookDetailVO detailRow(Long bookId, String code) {
		EbookDetailVO vo = new EbookDetailVO();
		vo.setId(1L);
		vo.setBookId(bookId);
		vo.setEbookCode(code);
		vo.setTitle("红楼梦");
		vo.setAuthor("曹雪芹");
		vo.setCategoryId(1L);
		vo.setCategoryName("文学");
		vo.setLanguage("zh");
		vo.setGenre("长篇小说（世情）");
		vo.setChapterCount(2);
		vo.setCharCount(10);
		vo.setFileSize(1234L);
		vo.setCoverUrl(null);
		vo.setSummary("简介");
		vo.setEpubKey("ebooks/epub/" + code + ".epub");
		vo.setContentKey("ebooks/content/" + code + ".json");
		vo.setStatus(1);
		return vo;
	}

	private static byte[] contentJson() {
		String json = "{\"code\":\"hlm\",\"gutenbergId\":24264,\"title\":\"红楼梦\",\"titleOriginal\":\"紅樓夢\","
				+ "\"author\":\"曹雪芹\",\"language\":\"zh\",\"genre\":\"长篇小说（世情）\","
				+ "\"chapterCount\":2,\"charCount\":10,\"chapters\":["
				+ "{\"index\":0,\"title\":\"第一回 甄士隐梦幻识通灵\",\"html\":\"<p>one</p>\"},"
				+ "{\"index\":1,\"title\":\"第二回\",\"html\":\"<p>two</p>\"}]}";
		return json.getBytes(StandardCharsets.UTF_8);
	}

}
