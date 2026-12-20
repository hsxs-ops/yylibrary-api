package com.example.api.service;

import com.example.api.dto.LoginDTO;
import com.example.api.dto.RegisterDTO;
import com.example.api.vo.LoginVO;
import com.example.api.vo.UserVO;

/**
 * 认证服务：注册 / 登录。
 */
public interface AuthService {

	UserVO register(RegisterDTO dto);

	/**
	 * 登录：启用 Cloudflare Turnstile 时先校验人机验证 token，再校验账号密码。
	 *
	 * @param dto      登录请求（用户名、密码、turnstileToken）
	 * @param remoteIp 客户端 IP，可为 null；用于 Turnstile 服务端校验的 remoteip 字段
	 */
	LoginVO login(LoginDTO dto, String remoteIp);

}
