package com.example.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 应用上下文与骨架接口测试。
 * <p>
 * 保持完整 Spring 上下文（包含 MyBatis-Plus 配置），依赖 Hikari
 * {@code initialization-fail-timeout: -1} 在无 MySQL、无 R2/Turnstile 凭证的环境下也能启动通过。
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void health() throws Exception {
		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(0))
				.andExpect(jsonPath("$.message").value("ok"))
				.andExpect(jsonPath("$.data.status").value("UP"));
	}

	@Test
	void notFoundReturnsUnifiedResponse() throws Exception {
		mockMvc.perform(get("/api/not-exist"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value(404))
				.andExpect(jsonPath("$.message").value("资源不存在"));
	}

}
