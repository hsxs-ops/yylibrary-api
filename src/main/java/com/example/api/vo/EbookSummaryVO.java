package com.example.api.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 电子书列表项视图对象。
 */
public class EbookSummaryVO {

	private Long bookId;

	private String ebookCode;

	private String title;

	private String author;

	private Long categoryId;

	private String categoryName;

	private String language;

	private String genre;

	private Integer chapterCount;

	private Integer charCount;

	private Long fileSize;

	private String coverUrl;

	private String summary;

	private String epubUrl;

	private Integer status;

	/** R2 对象 key，仅用于服务层拼接 epubUrl，不对外输出 */
	@JsonIgnore
	private String epubKey;

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public String getEbookCode() {
		return ebookCode;
	}

	public void setEbookCode(String ebookCode) {
		this.ebookCode = ebookCode;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getGenre() {
		return genre;
	}

	public void setGenre(String genre) {
		this.genre = genre;
	}

	public Integer getChapterCount() {
		return chapterCount;
	}

	public void setChapterCount(Integer chapterCount) {
		this.chapterCount = chapterCount;
	}

	public Integer getCharCount() {
		return charCount;
	}

	public void setCharCount(Integer charCount) {
		this.charCount = charCount;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}

	public String getCoverUrl() {
		return coverUrl;
	}

	public void setCoverUrl(String coverUrl) {
		this.coverUrl = coverUrl;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public String getEpubUrl() {
		return epubUrl;
	}

	public void setEpubUrl(String epubUrl) {
		this.epubUrl = epubUrl;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getEpubKey() {
		return epubKey;
	}

	public void setEpubKey(String epubKey) {
		this.epubKey = epubKey;
	}

}
