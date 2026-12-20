package com.example.api.service.impl;

import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.common.RoleConstants;
import com.example.api.dto.LoginDTO;
import com.example.api.dto.RegisterDTO;
import com.example.api.entity.SysUser;
import com.example.api.mapper.SysUserMapper;
import com.example.api.security.JwtUtil;
import com.example.api.security.LoginUser;
import com.example.api.service.AuthService;
import com.example.api.vo.LoginVO;
import com.example.api.vo.UserVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务实现：注册 / 登录。
 */
@Service
public class AuthServiceImpl implements AuthService {

	private final SysUserMapper sysUserMapper;

	private final PasswordEncoder passwordEncoder;

	private final JwtUtil jwtUtil;

	public AuthServiceImpl(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
		this.sysUserMapper = sysUserMapper;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
	}

	@Override
	public UserVO register(RegisterDTO dto) {
		String username = dto.getUsername().trim();
		if (sysUserMapper.selectByUsername(username) != null) {
			throw new BusinessException(ErrorCode.USERNAME_EXISTS);
		}
		SysUser user = new SysUser();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		user.setRealName(normalize(dto.getRealName()));
		user.setPhone(normalize(dto.getPhone()));
		user.setEmail(normalize(dto.getEmail()));
		user.setRole(RoleConstants.READER);
		user.setStatus(1);
		try {
			sysUserMapper.insert(user);
		} catch (DuplicateKeyException ex) {
			throw new BusinessException(ErrorCode.USERNAME_EXISTS);
		}
		return toVO(sysUserMapper.selectById(user.getId()));
	}

	@Override
	public LoginVO login(LoginDTO dto) {
		SysUser user = sysUserMapper.selectByUsername(dto.getUsername());
		if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
			throw new BusinessException(ErrorCode.LOGIN_FAILED);
		}
		if (user.getStatus() == null || user.getStatus() != 1) {
			throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
		}
		String token = jwtUtil.generateToken(new LoginUser(user.getId(), user.getUsername(), user.getRole()));
		return new LoginVO(token, toVO(user));
	}

	private UserVO toVO(SysUser user) {
		UserVO vo = new UserVO();
		vo.setId(user.getId());
		vo.setUsername(user.getUsername());
		vo.setRealName(user.getRealName());
		vo.setPhone(user.getPhone());
		vo.setEmail(user.getEmail());
		vo.setRole(user.getRole());
		vo.setStatus(user.getStatus());
		vo.setCreateTime(user.getCreateTime());
		return vo;
	}

	private static String normalize(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

}
