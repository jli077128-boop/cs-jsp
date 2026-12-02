package com.lab3.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 统一编码过滤器：所有请求/响应使用 UTF-8。
 * 注解只声明过滤器名，拦截路径和顺序以 web.xml 中的 filter-mapping 为准（第 1 个执行）。
 */
@WebFilter(filterName = "EncodingFilter")
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig config) {
        String enc = config.getInitParameter("encoding");
        if (enc != null && !enc.isEmpty()) {
            encoding = enc;
        }
        config.getServletContext().log("[EncodingFilter] init, encoding=" + encoding);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding(encoding);      // 解决 POST 表单中文乱码
        resp.setCharacterEncoding(encoding);     // 响应编码
        req.getServletContext().log("[EncodingFilter] #1 " + ((javax.servlet.http.HttpServletRequest) req).getRequestURI());
        chain.doFilter(req, resp);               // 放行给下一个过滤器
    }
}
