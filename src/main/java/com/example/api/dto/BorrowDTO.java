package com.example.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 借书请求 DTO。
 */
public class BorrowDTO {

	@NotNull(message = "图书 ID 不能为空")
	@Positive(message = "图书 ID 必须为正数")
	private Long bookId;

	public Long getBookId() {
		return bookId;
	}

	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}

}
