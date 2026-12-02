package com.lab3.dao;

import com.lab3.entity.SysUser;
import com.lab3.exception.DaoException;
import com.lab3.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 用户 DAO */
public class SysUserDao {

    private static final String SQL_FIND_BY_USERNAME =
            "SELECT id, username, password_hash, nickname, role FROM sys_user WHERE username = ?";

    public SysUser findByUsername(String username) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_USERNAME)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                SysUser u = new SysUser();
                u.setId(rs.getLong("id"));
                u.setUsername(rs.getString("username"));
                u.setPasswordHash(rs.getString("password_hash"));
                u.setNickname(rs.getString("nickname"));
                u.setRole(rs.getString("role"));
                return u;
            }
        } catch (SQLException e) {
            throw new DaoException("查询用户失败", e);
        }
    }
}
