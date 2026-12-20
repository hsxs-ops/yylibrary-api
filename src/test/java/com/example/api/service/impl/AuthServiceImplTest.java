package com.example.api.service.impl;

import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.dto.LoginDTO;
import com.example.api.entity.SysUser;
import com.example.api.mapper.SysUserMapper;
import com.example.api.security.JwtUtil;
import com.example.api.service.TurnstileService;
import com.example.api.vo.LoginVO;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * AuthServiceImpl 登录人机校验（Cloudflare Turnstile）单元测试，不依赖 Spring 上下文与数据库。
 */
class AuthServiceImplTest {

	private static final String CLIENT_IP = "203.0.113.10";

	private final SysUserMapper sysUserMapper = mock(SysUserMapper.class);

	private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

	private final JwtUtil jwtUtil = mock(JwtUtil.class);

	private final TurnstileService turnstileService = mock(TurnstileService.class);

	private final AuthServiceImpl authService = new AuthServiceImpl(sysUserMapper, passwordEncoder, jwtUtil,
			turnstileService);

	private static LoginDTO loginDTO(String token) {
		LoginDTO dto = new LoginDTO();
		dto.setUsername("reader01");
		dto.setPassword("reader123");
		dto.setTurnstileToken(token);
		return dto;
	}

	private static SysUser activeUser() {
		SysUser user = new SysUser();
		user.setId(2L);
		user.setUsername("reader01");
		user.setPassword("hashed-password");
		user.setRole("READER");
		user.setStatus(1);
		return user;
	}

	@Test
	void loginFailsWithTurnstileErrorWhenTokenRejected() {
		when(turnstileService.isConfigured()).thenReturn(true);
		when(turnstileService.verify("wrong-token", CLIENT_IP)).thenReturn(false);

		BusinessException ex = assertThrows(BusinessException.class,
				() -> authService.login(loginDTO("wrong-token"), CLIENT_IP));

		assertEquals(ErrorCode.TURNSTILE_FAILED.getCode(), ex.getCode());
		assertEquals(ErrorCode.TURNSTILE_FAILED.getMessage(), ex.getMessage());
		// 人机校验在账号密码校验之前执行，不查询数据库
		verifyNoInteractions(sysUserMapper, passwordEncoder);
	}

	@Test
	void loginRejectsMissingTokenWhenTurnstileEnabled() {
		when(turnstileService.isConfigured()).thenReturn(true);
		when(turnstileService.verify(null, CLIENT_IP)).thenReturn(false);

		BusinessException ex = assertThrows(BusinessException.class,
				() -> authService.login(loginDTO(null), CLIENT_IP));

		assertEquals(ErrorCode.TURNSTILE_FAILED.getCode(), ex.getCode());
		verifyNoInteractions(sysUserMapper);
	}

	@Test
	void loginSucceedsWhenTurnstilePassed() {
		when(turnstileService.isConfigured()).thenReturn(true);
		when(turnstileService.verify("valid-token", CLIENT_IP)).thenReturn(true);
		when(sysUserMapper.selectByUsername("reader01")).thenReturn(activeUser());
		when(passwordEncoder.matches("reader123", "hashed-password")).thenReturn(true);
		when(jwtUtil.generateToken(any())).thenReturn("jwt-token");

		LoginVO result = authService.login(loginDTO("valid-token"), CLIENT_IP);

		assertEquals("jwt-token", result.getToken());
		assertEquals("reader01", result.getUser().getUsername());
		verify(turnstileService).verify("valid-token", CLIENT_IP);
	}

	@Test
	void loginSkipsTurnstileWhenNotConfigured() {
		when(turnstileService.isConfigured()).thenReturn(false);
		when(sysUserMapper.selectByUsername("reader01")).thenReturn(activeUser());
		when(passwordEncoder.matches("reader123", "hashed-password")).thenReturn(true);
		when(jwtUtil.generateToken(any())).thenReturn("jwt-token");

		LoginVO result = authService.login(loginDTO(null), CLIENT_IP);

		assertEquals("jwt-token", result.getToken());
		verify(turnstileService, never()).verify(any(), any());
	}

	@Test
	void loginStillFailsOnWrongPasswordWhenTurnstilePassed() {
		when(turnstileService.isConfigured()).thenReturn(true);
		when(turnstileService.verify("valid-token", CLIENT_IP)).thenReturn(true);
		when(sysUserMapper.selectByUsername("reader01")).thenReturn(activeUser());
		when(passwordEncoder.matches("reader123", "hashed-password")).thenReturn(false);

		BusinessException ex = assertThrows(BusinessException.class,
				() -> authService.login(loginDTO("valid-token"), CLIENT_IP));

		assertEquals(ErrorCode.LOGIN_FAILED.getCode(), ex.getCode());
		verify(jwtUtil, never()).generateToken(any());
	}

}
