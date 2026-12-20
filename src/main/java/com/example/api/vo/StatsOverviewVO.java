package com.example.api.vo;

/**
 * 统计总览视图对象。
 */
public class StatsOverviewVO {

	private Long bookTitleCount;

	private Long totalStock;

	private Long availableStock;

	private Long readerCount;

	private Long borrowingCount;

	private Long overdueCount;

	public Long getBookTitleCount() {
		return bookTitleCount;
	}

	public void setBookTitleCount(Long bookTitleCount) {
		this.bookTitleCount = bookTitleCount;
	}

	public Long getTotalStock() {
		return totalStock;
	}

	public void setTotalStock(Long totalStock) {
		this.totalStock = totalStock;
	}

	public Long getAvailableStock() {
		return availableStock;
	}

	public void setAvailableStock(Long availableStock) {
		this.availableStock = availableStock;
	}

	public Long getReaderCount() {
		return readerCount;
	}

	public void setReaderCount(Long readerCount) {
		this.readerCount = readerCount;
	}

	public Long getBorrowingCount() {
		return borrowingCount;
	}

	public void setBorrowingCount(Long borrowingCount) {
		this.borrowingCount = borrowingCount;
	}

	public Long getOverdueCount() {
		return overdueCount;
	}

	public void setOverdueCount(Long overdueCount) {
		this.overdueCount = overdueCount;
	}

}
