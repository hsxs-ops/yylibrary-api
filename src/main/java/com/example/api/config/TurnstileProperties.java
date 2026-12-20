package com.example.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Cloudflare Turnstile 配置绑定（前缀 {@code turnstile}）。
 * <p>
 * 生效规则：{@link #enabled} 默认为 true，但仅当 {@link #secretKey} 非空白时才视为已配置
 * （见 {@link #isActive()}）。显式设置 {@code TURNSTILE_ENABLED=false} 可强制关闭。
 * 凭证为空时不会发起任何网络请求。
 */
@Component
@ConfigurationProperties(prefix = "turnstile")
public class TurnstileProperties {

	/** Turnstile 服务端密钥（secret key），默认空 */
	private String secretKey = "";

	/** 校验接口地址 */
	private String verifyUrl = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

	/** 总开关，默认 true；实际生效还要求 secretKey 非空 */
	private boolean enabled = true;

	/**
	 * 是否处于可用状态：开关打开且 secretKey 非空白。
	 */
	public boolean isActive() {
		return enabled && StringUtils.hasText(secretKey);
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	public String getVerifyUrl() {
		return verifyUrl;
	}

	public void setVerifyUrl(String verifyUrl) {
		this.verifyUrl = verifyUrl;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

}
