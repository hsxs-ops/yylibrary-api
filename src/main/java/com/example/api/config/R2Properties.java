package com.example.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Cloudflare R2 配置绑定（前缀 {@code r2}）。所有字段默认空，凭证为空时不创建 S3Client。
 */
@Component
@ConfigurationProperties(prefix = "r2")
public class R2Properties {

	/** S3 兼容接口地址，形如 https://<account-id>.r2.cloudflarestorage.com */
	private String endpoint = "";

	/** Access Key ID */
	private String accessKeyId = "";

	/** Secret Access Key */
	private String secretAccessKey = "";

	/** 存储桶名称 */
	private String bucket = "";

	/** 公开访问基础 URL（自定义域名或 r2.dev 地址），末尾是否带斜杠均可 */
	private String publicBaseUrl = "";

	public String getEndpoint() {
		return endpoint;
	}

	public void setEndpoint(String endpoint) {
		this.endpoint = endpoint;
	}

	public String getAccessKeyId() {
		return accessKeyId;
	}

	public void setAccessKeyId(String accessKeyId) {
		this.accessKeyId = accessKeyId;
	}

	public String getSecretAccessKey() {
		return secretAccessKey;
	}

	public void setSecretAccessKey(String secretAccessKey) {
		this.secretAccessKey = secretAccessKey;
	}

	public String getBucket() {
		return bucket;
	}

	public void setBucket(String bucket) {
		this.bucket = bucket;
	}

	public String getPublicBaseUrl() {
		return publicBaseUrl;
	}

	public void setPublicBaseUrl(String publicBaseUrl) {
		this.publicBaseUrl = publicBaseUrl;
	}

}
