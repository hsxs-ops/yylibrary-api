package com.example.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 状态变更请求 DTO（0 / 1）。
 */
public class StatusDTO {

	@NotNull(message = "状态不能为空")
	@Min(value = 0, message = "状态只能为 0 或 1")
	@Max(value = 1, message = "状态只能为 0 或 1")
	private Integer status;

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

}
