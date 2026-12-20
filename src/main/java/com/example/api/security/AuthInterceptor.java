package com.example.api.security;

import java.util.Arrays;

import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.entity.SysUser;
import com.example.api.mapper.SysUserMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 鉴权拦截器：解析 Bearer token → 查库校验用户状态与角色 → 写入 {@link UserContext} → 校验 {@link RequireRole}。
 * <p>
 * 异常以 {@link BusinessException} 抛出，由 GlobalExceptionHandler 统一输出 JSON。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

	private static final String BEARER_PREFIX = "Bearer ";

	private final JwtUtil jwtUtil;

	private final SysUserMapper sysUserMapper;

	public AuthInterceptor(JwtUtil jwtUtil, SysUserMapper sysUserMapper) {
		this.jwtUtil = jwtUtil;
		this.sysUserMapper = sysUserMapper;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
		// CORS 预检请求直接放行
		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			return true;
		}

		// 非 Controller 方法（如未匹配到接口时兜底的静态资源处理器 ResourceHttpRequestHandler）不鉴权，
		// 交由 Spring MVC 抛出 NoResourceFoundException，由 GlobalExceptionHandler 统一返回 404。
		if (!(handler instanceof HandlerMethod handlerMethod)) {
			return true;
		}

		// 1. 取 Authorization 头
		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith(BEARER_PREFIX)) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "未登录或登录已失效");
		}
		String token = header.substring(BEARER_PREFIX.length()).trim();
		if (token.isEmpty()) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "未登录或登录已失效");
		}

		// 2. 解析并校验 token
		LoginUser tokenUser;
		try {
			tokenUser = jwtUtil.parseToken(token);
		} catch (JwtException | IllegalArgumentException ex) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "登录已失效，请重新登录");
		}

		// 3. 查库校验用户存在性与状态，角色以数据库为准
		SysUser user = tokenUser.userId() == null ? null : sysUserMapper.selectById(tokenUser.userId());
		if (user == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "未登录或登录已失效");
		}
		if (user.getStatus() == null || user.getStatus() != 1) {
			throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "账号已被禁用");
		}

		// 4. 写入上下文；后续若抛异常需清理 ThreadLocal，避免线程复用泄漏
		UserContext.set(new LoginUser(user.getId(), user.getUsername(), user.getRole()));
		try {
			// 5. 角色校验：方法注解优先于类注解
			RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
			if (requireRole == null) {
				requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
			}
			if (requireRole != null && !Arrays.asList(requireRole.value()).contains(user.getRole())) {
				throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "无权限访问");
			}
		} catch (RuntimeException ex) {
			UserContext.clear();
			throw ex;
		}
		return true;
	}

	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
			Exception ex) {
		UserContext.clear();
	}

}
