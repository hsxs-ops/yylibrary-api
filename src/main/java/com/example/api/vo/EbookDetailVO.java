package com.example.api.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 电子书详情视图对象：列表信息 + 章节目录。
 */
public class EbookDetailVO extends EbookSummaryVO {

	/** ebook.id，仅用于内部映射，不对外输出 */
	@JsonIgnore
	private Long id;

	/** R2 章节 JSON 对象 key，仅用于服务层下载解析，不对外输出 */
	@JsonIgnore
	private String contentKey;

	private List<ChapterItemVO> chapters;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getContentKey() {
		return contentKey;
	}

	public void setContentKey(String contentKey) {
		this.contentKey = contentKey;
	}

	public List<ChapterItemVO> getChapters() {
		return chapters;
	}

	public void setChapters(List<ChapterItemVO> chapters) {
		this.chapters = chapters;
	}

}
