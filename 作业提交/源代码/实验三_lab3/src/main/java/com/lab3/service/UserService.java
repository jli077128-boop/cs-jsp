package com.lab3.service;

import com.lab3.dao.SysUserDao;
import com.lab3.entity.SysUser;
import com.lab3.exception.BizException;
import com.lab3.util.PasswordUtil;

/** 用户业务层：登录校验 */
public class UserService {

    private final SysUserDao sysUserDao = new SysUserDao();

    public SysUser login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new BizException("用户名和密码不能为空");
        }
        SysUser user = sysUserDao.findByUsername(username.trim());
        if (user == null || !user.getPasswordHash().equals(PasswordUtil.sha256(password))) {
            throw new BizException("用户名或密码错误");   // 不区分“用户不存在”和“密码错”，避免枚举账号
        }
        user.setPasswordHash(null);                       // 放进 Session 前去掉密码摘要
        return user;
    }
}
