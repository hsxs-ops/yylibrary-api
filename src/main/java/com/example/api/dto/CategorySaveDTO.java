package com.example.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 新增 / 编辑分类请求 DTO。
 */
public class CategorySaveDTO {

	@NotBlank(message = "分类名称不能为空")
	@Size(max = 50, message = "分类名称长度不能超过 50")
	private String name;

	@Min(value = 0, message = "排序值最小为 0")
	@Max(value = 9999, message = "排序值最大为 9999")
	private Integer sort;

	@Size(max = 200, message = "备注长度不能超过 200")
	private String remark;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getSort() {
		return sort;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

}
