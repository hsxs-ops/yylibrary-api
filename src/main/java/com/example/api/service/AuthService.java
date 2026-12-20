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

	LoginVO login(LoginDTO dto);

}
