package com.lab3.controller;

import com.lab3.entity.SysUser;
import com.lab3.exception.BizException;
import com.lab3.filter.LoginFilter;
import com.lab3.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 登录：GET 显示登录页，POST 校验用户名密码并写入 HttpSession */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/jsp/login.jsp";
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String redirect = req.getParameter("redirect");
        try {
            SysUser user = userService.login(username, password);
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();                          // 登录前废弃旧 Session，防止会话固定攻击
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(LoginFilter.SESSION_USER, user);   // 写入登录用户
            session.setMaxInactiveInterval(30 * 60);                 // 30 分钟无操作过期
            log("[login] 用户 " + user.getUsername() + " 登录成功，sessionId=" + session.getId());
            boolean safe = redirect != null && redirect.startsWith(req.getContextPath() + "/");
            resp.sendRedirect(safe ? redirect : req.getContextPath() + "/ticket");
        } catch (BizException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher(VIEW).forward(req, resp);
        }
    }
}
