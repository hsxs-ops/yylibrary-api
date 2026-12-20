package com.example.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * 新增 / 编辑图书请求 DTO（不含 status / availableStock）。
 */
public class BookSaveDTO {

	@NotBlank(message = "ISBN 不能为空")
	@Size(max = 20, message = "ISBN 长度不能超过 20")
	private String isbn;

	@NotBlank(message = "书名不能为空")
	@Size(max = 200, message = "书名长度不能超过 200")
	private String title;

	@Size(max = 100, message = "作者长度不能超过 100")
	private String author;

	@Size(max = 100, message = "出版社长度不能超过 100")
	private String publisher;

	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate publishDate;

	@NotNull(message = "分类不能为空")
	@Positive(message = "分类 ID 必须为正数")
	private Long categoryId;

	@Size(max = 255, message = "封面地址长度不能超过 255")
	private String coverUrl;

	@DecimalMin(value = "0.00", message = "价格不能小于 0")
	@Digits(integer = 8, fraction = 2, message = "价格最多 8 位整数、2 位小数")
	private BigDecimal price;

	@Size(max = 50, message = "馆藏位置长度不能超过 50")
	private String location;

	@Size(max = 2000, message = "简介长度不能超过 2000")
	private String summary;

	@NotNull(message = "总库存不能为空")
	@Min(value = 1, message = "总库存最小为 1")
	@Max(value = 9999, message = "总库存最大为 9999")
	private Integer totalStock;

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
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

	public String getPublisher() {
		return publisher;
	}

	public void setPublisher(String publisher) {
		this.publisher = publisher;
	}

	public LocalDate getPublishDate() {
		return publishDate;
	}

	public void setPublishDate(LocalDate publishDate) {
		this.publishDate = publishDate;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public String getCoverUrl() {
		return coverUrl;
	}

	public void setCoverUrl(String coverUrl) {
		this.coverUrl = coverUrl;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public Integer getTotalStock() {
		return totalStock;
	}

	public void setTotalStock(Integer totalStock) {
		this.totalStock = totalStock;
	}

}
