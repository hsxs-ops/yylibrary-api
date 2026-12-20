package com.example.api.vo;

/**
 * 热门图书排行视图对象。
 */
public class HotBookVO {

	private Long bookId;

	private String title;

	private String author;

	private Long borrowCount;

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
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

	public Long getBorrowCount() {
		return borrowCount;
	}

	public void setBorrowCount(Long borrowCount) {
		this.borrowCount = borrowCount;
	}

}
