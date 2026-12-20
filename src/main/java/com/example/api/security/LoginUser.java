package com.example.api.security;

/**
 * 当前登录用户（由 JWT 解析而来，角色以数据库为准）。
 */
public record LoginUser(Long userId, String username, String role) {
}
