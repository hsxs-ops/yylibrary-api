package com.example.api.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.api.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper（全部注解 / Wrapper，无 XML）。
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

	/** 按用户名查询用户 */
	default SysUser selectByUsername(String username) {
		return selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
	}

}
