package com.example.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 管理员重置读者密码请求 DTO。
 */
public class ResetPasswordDTO {

	@NotBlank(message = "新密码不能为空")
	@Size(min = 6, max = 32, message = "新密码长度须为 6-32 位")
	private String newPassword;

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

}
