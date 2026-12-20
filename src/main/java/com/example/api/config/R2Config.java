package com.example.api.config;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

/**
 * R2 对象存储客户端配置。
 * <p>
 * 仅当 {@code r2.endpoint}、{@code r2.access-key-id}、{@code r2.secret-access-key} 三者均非空白时
 * 才创建 {@link S3Client} Bean；凭证为空时跳过创建，应用可正常启动。
 * {@code S3Client.builder().build()} 只构造客户端，不发起任何网络请求。
 */
@Configuration
public class R2Config {

	private static final Logger log = LoggerFactory.getLogger(R2Config.class);

	@Bean
	@Conditional(R2ConfiguredCondition.class)
	public S3Client s3Client(R2Properties properties) {
		log.info("Initializing Cloudflare R2 S3Client, endpoint={}", properties.getEndpoint());
		return S3Client.builder()
				.endpointOverride(URI.create(properties.getEndpoint().trim()))
				.region(Region.of("auto"))
				.credentialsProvider(StaticCredentialsProvider.create(
						AwsBasicCredentials.create(properties.getAccessKeyId().trim(),
								properties.getSecretAccessKey().trim())))
				.serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
				.build();
	}

	/**
	 * 三项 R2 凭证均非空白时才匹配。使用自定义 Condition 而非 @ConditionalOnProperty，
	 * 因为 application.yml 中占位属性始终存在（可能解析为空串）。
	 */
	static class R2ConfiguredCondition implements Condition {

		@Override
		public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
			return StringUtils.hasText(context.getEnvironment().getProperty("r2.endpoint"))
					&& StringUtils.hasText(context.getEnvironment().getProperty("r2.access-key-id"))
					&& StringUtils.hasText(context.getEnvironment().getProperty("r2.secret-access-key"));
		}

	}

}
