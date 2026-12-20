package com.example.api.controller;

import java.util.Map;

import com.example.api.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查接口（骨架期唯一业务接口）。
 * <p>
 * 公开访问，不依赖数据库、R2、Turnstile；只要应用进程启动即可返回 UP。
 */
@RestController
public class HealthController {

	@GetMapping("/api/health")
	public ApiResponse<Map<String, String>> health() {
		return ApiResponse.ok(Map.of("status", "UP"));
	}

}
