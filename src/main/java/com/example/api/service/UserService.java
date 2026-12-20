package com.example.api.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.dto.PasswordDTO;
import com.example.api.dto.ProfileDTO;
import com.example.api.vo.UserVO;

/**
 * 用户服务：当前用户 / 资料 / 改密 / 读者管理。
 */
public interface UserService {

	UserVO getCurrentUser();

	UserVO updateProfile(ProfileDTO dto);

	void changePassword(PasswordDTO dto);

	IPage<UserVO> pageReaders(String keyword, int page, int size);

	UserVO updateReaderStatus(Long id, Integer status);

	void resetReaderPassword(Long id, String newPassword);

}
