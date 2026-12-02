package com.lab3.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录检查过滤器（web.xml 中第 2 个执行，拦截 /*）。
 * 放行规则：登录页 /login、静态资源 /static/*、站点图标；其余请求必须已登录。
 */
@WebFilter(filterName = "LoginFilter")
public class LoginFilter implements Filter {

    public static final String SESSION_USER = "loginUser";

    @Override
    public void init(FilterConfig config) {
        config.getServletContext().log("[LoginFilter] init");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isWhiteList(path)) {                                  // 1. 白名单直接放行
            chain.doFilter(req, resp);
            return;
        }
        HttpSession session = req.getSession(false);              // 2. 不主动创建 Session
        if (session != null && session.getAttribute(SESSION_USER) != null) {
            req.getServletContext().log("[LoginFilter]    #2 已登录，放行 " + path);
            chain.doFilter(req, resp);
            return;
        }
        // 3. 未登录：记住原地址，重定向到登录页
        String target = req.getRequestURI() + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
        req.getServletContext().log("[LoginFilter]    #2 未登录，拦截 " + path + " -> /login");
        resp.sendRedirect(req.getContextPath() + "/login?redirect="
                + URLEncoder.encode(target, StandardCharsets.UTF_8.name()));
    }

    private boolean isWhiteList(String path) {
        return path.equals("/login") || path.startsWith("/static/") || path.equals("/favicon.ico");
    }
}
