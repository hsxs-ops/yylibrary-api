package com.example.api.controller.admin;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.example.api.common.ApiResponse;
import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.security.RequireRole;
import com.example.api.service.R2StorageService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 管理端上传接口（/api/admin/uploads，仅 LIBRARIAN）。
 */
@RestController
@RequestMapping("/api/admin/uploads")
@Validated
@RequireRole("LIBRARIAN")
public class AdminUploadController {

	/** 封面图片大小上限：2MB */
	private static final long MAX_COVER_SIZE = 2L * 1024 * 1024;

	/** 允许的图片 MIME 类型 → 文件扩展名 */
	private static final Map<String, String> COVER_EXTENSIONS = Map.of(
			"image/jpeg", "jpg",
			"image/png", "png",
			"image/webp", "webp");

	private final R2StorageService r2StorageService;

	public AdminUploadController(R2StorageService r2StorageService) {
		this.r2StorageService = r2StorageService;
	}

	@PostMapping("/cover")
	public ApiResponse<Map<String, String>> uploadCover(
			@RequestParam(value = "file", required = false) MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "请选择要上传的图片");
		}
		if (file.getSize() > MAX_COVER_SIZE) {
			throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "图片大小不能超过 2MB");
		}
		String contentType = file.getContentType() == null ? ""
				: file.getContentType().trim().toLowerCase(Locale.ROOT);
		String extension = COVER_EXTENSIONS.get(contentType);
		if (extension == null) {
			throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "仅支持 jpg/png/webp 格式的图片");
		}
		byte[] bytes;
		try {
			bytes = file.getBytes();
		} catch (IOException ex) {
			throw new BusinessException(ErrorCode.INTERNAL_ERROR.getCode(), "读取上传文件失败");
		}
		String key = "covers/" + UUID.randomUUID() + "." + extension;
		String url = r2StorageService.upload(bytes, key, contentType);
		return ApiResponse.ok(Map.of("url", url));
	}

}
