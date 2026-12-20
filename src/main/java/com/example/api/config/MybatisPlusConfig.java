package com.example.api.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置：仅注册分页插件（依赖 mybatis-plus-jsqlparser），不在此处建立数据库连接。
 */
@Configuration
public class MybatisPlusConfig {

	/** 单页最大条数上限，防止恶意大分页 */
	private static final long MAX_PAGE_LIMIT = 100L;

	@Bean
	public MybatisPlusInterceptor mybatisPlusInterceptor() {
		MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
		PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
		paginationInterceptor.setMaxLimit(MAX_PAGE_LIMIT);
		interceptor.addInnerInterceptor(paginationInterceptor);
		return interceptor;
	}

}
