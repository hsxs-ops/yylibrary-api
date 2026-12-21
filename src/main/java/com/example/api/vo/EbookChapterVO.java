package com.example.api.vo;

/**
 * 电子书单章内容视图对象。
 */
public class EbookChapterVO {

	private Long bookId;

	private String bookTitle;

	private Integer index;

	private String title;

	private String contentHtml;

	private Integer prevIndex;

	private Integer nextIndex;

	private Integer chapterCount;

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

	public String getBookTitle() {
		return bookTitle;
	}

	public void setBookTitle(String bookTitle) {
		this.bookTitle = bookTitle;
	}

	public Integer getIndex() {
		return index;
	}

	public void setIndex(Integer index) {
		this.index = index;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContentHtml() {
		return contentHtml;
	}

	public void setContentHtml(String contentHtml) {
		this.contentHtml = contentHtml;
	}

	public Integer getPrevIndex() {
		return prevIndex;
	}

	public void setPrevIndex(Integer prevIndex) {
		this.prevIndex = prevIndex;
	}

	public Integer getNextIndex() {
		return nextIndex;
	}

	public void setNextIndex(Integer nextIndex) {
		this.nextIndex = nextIndex;
	}

	public Integer getChapterCount() {
		return chapterCount;
	}

	public void setChapterCount(Integer chapterCount) {
		this.chapterCount = chapterCount;
	}

}
