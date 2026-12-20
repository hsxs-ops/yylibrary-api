package com.example.api.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.common.BusinessException;
import com.example.api.common.ErrorCode;
import com.example.api.common.RoleConstants;
import com.example.api.dto.PasswordDTO;
import com.example.api.dto.ProfileDTO;
import com.example.api.entity.SysUser;
import com.example.api.mapper.SysUserMapper;
import com.example.api.security.UserContext;
import com.example.api.service.UserService;
import com.example.api.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现。
 */
@Service
public class UserServiceImpl implements UserService {

	private final SysUserMapper sysUserMapper;

	private final PasswordEncoder passwordEncoder;

	public UserServiceImpl(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder) {
		this.sysUserMapper = sysUserMapper;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public UserVO getCurrentUser() {
		SysUser user = sysUserMapper.selectById(UserContext.getUserId());
		if (user == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "未登录或登录已失效");
		}
		return toVO(user);
	}

	@Override
	public UserVO updateProfile(ProfileDTO dto) {
		Long userId = UserContext.getUserId();
		sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
				.eq(SysUser::getId, userId)
				.set(SysUser::getRealName, normalize(dto.getRealName()))
				.set(SysUser::getPhone, normalize(dto.getPhone()))
				.set(SysUser::getEmail, normalize(dto.getEmail())));
		return toVO(sysUserMapper.selectById(userId));
	}

	@Override
	public void changePassword(PasswordDTO dto) {
		Long userId = UserContext.getUserId();
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED.getCode(), "未登录或登录已失效");
		}
		if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
			throw new BusinessException(ErrorCode.OLD_PASSWORD_INCORRECT);
		}
		sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
				.eq(SysUser::getId, userId)
				.set(SysUser::getPassword, passwordEncoder.encode(dto.getNewPassword())));
	}

	@Override
	public IPage<UserVO> pageReaders(String keyword, int page, int size) {
		String kw = normalize(keyword);
		LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
				.eq(SysUser::getRole, RoleConstants.READER);
		if (kw != null) {
			wrapper.and(w -> w.like(SysUser::getUsername, kw)
					.or().like(SysUser::getRealName, kw)
					.or().like(SysUser::getPhone, kw));
		}
		wrapper.orderByAsc(SysUser::getId);
		Page<SysUser> result = sysUserMapper.selectPage(new Page<>(page, size), wrapper);
		return result.convert(this::toVO);
	}

	@Override
	public UserVO updateReaderStatus(Long id, Integer status) {
		SysUser user = requireReader(id);
		sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
				.eq(SysUser::getId, user.getId())
				.set(SysUser::getStatus, status));
		return toVO(sysUserMapper.selectById(id));
	}

	@Override
	public void resetReaderPassword(Long id, String newPassword) {
		SysUser user = requireReader(id);
		sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
				.eq(SysUser::getId, user.getId())
				.set(SysUser::getPassword, passwordEncoder.encode(newPassword)));
	}

	private SysUser requireReader(Long id) {
		SysUser user = sysUserMapper.selectById(id);
		if (user == null || !RoleConstants.READER.equals(user.getRole())) {
			throw new BusinessException(ErrorCode.READER_NOT_FOUND);
		}
		return user;
	}

	private UserVO toVO(SysUser user) {
		UserVO vo = new UserVO();
		vo.setId(user.getId());
		vo.setUsername(user.getUsername());
		vo.setRealName(user.getRealName());
		vo.setPhone(user.getPhone());
		vo.setEmail(user.getEmail());
		vo.setRole(user.getRole());
		vo.setStatus(user.getStatus());
		vo.setCreateTime(user.getCreateTime());
		return vo;
	}

	private static String normalize(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

}
