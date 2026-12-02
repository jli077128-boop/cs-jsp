package com.lab3.controller;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 注销：销毁 Session 后回到登录页 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            log("[logout] sessionId=" + session.getId() + " 已注销");
            session.invalidate();                          // 销毁会话，Session 中所有属性失效
        }
        resp.sendRedirect(req.getContextPath() + "/login?logout=1");
    }
}
