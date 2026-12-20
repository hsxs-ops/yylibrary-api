package com.example.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登录请求 DTO。
 */
public class LoginDTO {

	@NotBlank(message = "用户名不能为空")
	@Size(max = 50, message = "用户名长度不能超过 50")
	private String username;

	@NotBlank(message = "密码不能为空")
	@Size(max = 32, message = "密码长度不能超过 32")
	private String password;

	/** Cloudflare Turnstile 人机验证 token（单次有效，可选：仅在服务端启用 Turnstile 时校验） */
	@Size(max = 2048, message = "人机验证令牌过长")
	private String turnstileToken;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getTurnstileToken() {
		return turnstileToken;
	}

	public void setTurnstileToken(String turnstileToken) {
		this.turnstileToken = turnstileToken;
	}

}
