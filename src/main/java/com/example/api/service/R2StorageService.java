package com.example.api.service;

import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.config.R2Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/**
 * Cloudflare R2 对象存储服务骨架。
 * <p>
 * 通过 {@link ObjectProvider} 延迟获取 {@link S3Client}：未配置 R2 凭证时不创建客户端，
 * 构造与启动阶段不访问网络；仅在真正调用 {@link #upload(byte[], String, String)} 时才要求已配置。
 */
@Service
public class R2StorageService {

	private static final Logger log = LoggerFactory.getLogger(R2StorageService.class);

	private final R2Properties properties;

	private final ObjectProvider<S3Client> s3ClientProvider;

	public R2StorageService(R2Properties properties, ObjectProvider<S3Client> s3ClientProvider) {
		this.properties = properties;
		this.s3ClientProvider = s3ClientProvider;
	}

	/**
	 * R2 是否可用：S3Client 已创建且 bucket 非空白。
	 */
	public boolean isConfigured() {
		return s3ClientProvider.getIfAvailable() != null && StringUtils.hasText(properties.getBucket());
	}

	/**
	 * 上传字节内容到 R2。
	 *
	 * @param content     文件内容
	 * @param key         对象 key（可带或不带前导斜杠，内部会规范化）
	 * @param contentType MIME 类型，可为 null（为空时不设置 Content-Type）
	 * @return 公开访问 URL；未配置 {@code r2.public-base-url} 时返回规范化后的对象 key
	 * @throws BusinessException 未配置 R2（code=500）时抛出
	 */
	public String upload(byte[] content, String key, String contentType) {
		S3Client client = s3ClientProvider.getIfAvailable();
		if (client == null || !StringUtils.hasText(properties.getBucket())) {
			throw new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "对象存储未配置");
		}
		String normalizedKey = normalizeKey(key);
		PutObjectRequest.Builder builder = PutObjectRequest.builder()
				.bucket(properties.getBucket().trim())
				.key(normalizedKey);
		if (StringUtils.hasText(contentType)) {
			builder.contentType(contentType.trim());
		}
		client.putObject(builder.build(), RequestBody.fromBytes(content));
		log.info("Uploaded object to R2: bucket={}, key={}, size={}",
				properties.getBucket(), normalizedKey, content.length);
		return publicUrl(normalizedKey);
	}

	/**
	 * 从 R2 下载对象内容。
	 *
	 * @param key 对象 key（可带或不带前导斜杠，内部会规范化）
	 * @return 对象字节内容
	 * @throws BusinessException 未配置 R2（code=500「对象存储未配置」）或下载失败（code=1023）时抛出
	 */
	public byte[] download(String key) {
		S3Client client = s3ClientProvider.getIfAvailable();
		if (client == null || !StringUtils.hasText(properties.getBucket())) {
			throw new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "对象存储未配置");
		}
		String normalizedKey = normalizeKey(key);
		if (!StringUtils.hasText(normalizedKey)) {
			throw new BusinessException(ErrorCode.EBOOK_CONTENT_UNAVAILABLE);
		}
		String bucket = properties.getBucket().trim();
		try {
			ResponseBytes<GetObjectResponse> object = client.getObjectAsBytes(
					GetObjectRequest.builder().bucket(bucket).key(normalizedKey).build());
			return object.asByteArray();
		} catch (S3Exception ex) {
			log.warn("Failed to download object from R2: bucket={}, key={}, status={}",
					bucket, normalizedKey, ex.statusCode());
			throw new BusinessException(ErrorCode.EBOOK_CONTENT_UNAVAILABLE);
		} catch (SdkClientException ex) {
			log.warn("Failed to download object from R2: bucket={}, key={}, error={}",
					bucket, normalizedKey, ex.getClass().getSimpleName());
			throw new BusinessException(ErrorCode.EBOOK_CONTENT_UNAVAILABLE);
		}
	}

	/**
	 * 拼接公开访问 URL：{@code publicBaseUrl（去尾斜杠） + "/" + key（去首斜杠）}。
	 * 未配置 {@code r2.public-base-url} 时返回规范化后的 key（而非空串，便于调用方直接入库/返回）。
	 */
	public String publicUrl(String key) {
		String normalizedKey = normalizeKey(key);
		String base = properties.getPublicBaseUrl();
		if (!StringUtils.hasText(base)) {
			return normalizedKey;
		}
		String trimmedBase = base.trim();
		while (trimmedBase.endsWith("/")) {
			trimmedBase = trimmedBase.substring(0, trimmedBase.length() - 1);
		}
		return trimmedBase + "/" + normalizedKey;
	}

	private String normalizeKey(String key) {
		if (key == null) {
			return "";
		}
		String normalized = key.trim();
		while (normalized.startsWith("/")) {
			normalized = normalized.substring(1);
		}
		return normalized;
	}

}
