package com.example.api.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

/**
 * JWT 工具（jjwt 0.12.x 新 API，HS256）。
 * <p>
 * Claims：sub=userId、username、role。构造期仅初始化密钥，不连库不联网。
 */
@Component
public class JwtUtil {

	private final SecretKey key;

	private final long expireMs;

	public JwtUtil(@Value("${jwt.secret}") String secret, @Value("${jwt.expire-ms}") long expireMs) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expireMs = expireMs;
	}

	/** 生成 token */
	public String generateToken(LoginUser user) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
				.subject(String.valueOf(user.userId()))
				.claim("username", user.username())
				.claim("role", user.role())
				.issuedAt(new Date(now))
				.expiration(new Date(now + expireMs))
				.signWith(key)
				.compact();
	}

	/**
	 * 解析并校验 token（签名 / 过期）。
	 *
	 * @throws io.jsonwebtoken.JwtException token 非法或过期
	 * @throws IllegalArgumentException token 为空或 claims 非法
	 */
	public LoginUser parseToken(String token) {
		Claims claims = Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
		Long userId = Long.valueOf(claims.getSubject());
		String username = claims.get("username", String.class);
		String role = claims.get("role", String.class);
		return new LoginUser(userId, username, role);
	}

}
