package com.example.api.service;

import java.util.LinkedHashMap;
import java.util.Map;

import com.example.api.config.TurnstileProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

/**
 * Cloudflare Turnstile 人机校验服务骨架（本阶段仅封装校验能力，不强制业务接口调用）。
 * <p>
 * 未配置 secretKey（或显式关闭）时 {@link #verify(String, String)} 直接返回 false 且不发网络请求；
 * 网络或解析异常同样返回 false，仅记录 warn 日志，不向上抛出。
 */
@Service
public class TurnstileService {

	private static final Logger log = LoggerFactory.getLogger(TurnstileService.class);

	private final TurnstileProperties properties;

	private final RestClient restClient;

	public TurnstileService(TurnstileProperties properties) {
		this.properties = properties;
		this.restClient = RestClient.builder().build();
	}

	/**
	 * 是否已配置并启用 Turnstile（enabled=true 且 secretKey 非空白）。
	 */
	public boolean isConfigured() {
		return properties.isActive();
	}

	/**
	 * 校验 Turnstile token。
	 *
	 * @param token    前端 Turnstile 组件返回的 token
	 * @param remoteIp 客户端 IP，可为 null / 空白（为空时不提交 remoteip）
	 * @return 校验是否通过
	 */
	public boolean verify(String token, String remoteIp) {
		if (!isConfigured()) {
			log.debug("Turnstile is not configured, skip verification and return false");
			return false;
		}
		if (!StringUtils.hasText(token)) {
			log.debug("Turnstile token is blank, return false");
			return false;
		}
		try {
			MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
			form.add("secret", properties.getSecretKey());
			form.add("response", token);
			if (StringUtils.hasText(remoteIp)) {
				form.add("remoteip", remoteIp.trim());
			}

			@SuppressWarnings("unchecked")
			Map<String, Object> body = restClient.post()
					.uri(properties.getVerifyUrl())
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.body(form)
					.retrieve()
					.body(Map.class);

			boolean success = body != null && Boolean.TRUE.equals(body.get("success"));
			if (!success) {
				log.debug("Turnstile verification not passed: {}", body);
			}
			return success;
		}
		catch (Exception ex) {
			log.warn("Turnstile verification request failed: {}", ex.getMessage());
			return false;
		}
	}

}
