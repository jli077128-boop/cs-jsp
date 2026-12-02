package com.lab1.servlet;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet(name = "HelloServlet", urlPatterns = "/hello")
public class HelloServlet extends HttpServlet {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        log("[init] HelloServlet 初始化完成");
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        log("[service] 收到请求：" + req.getMethod() + " " + req.getRequestURI());
        super.service(req, resp);   // 交给父类按请求方法分发到 doGet/doPost
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String name = req.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            name = "访客";
        }
        String now = LocalDateTime.now().format(FMT);

        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
            out.println("<title>Hello</title></head><body>");
            out.println("<h2>你好，" + escape(name) + "！</h2>");
            out.println("<p>服务器当前时间：" + now + "</p>");
            out.println("<p>这是李嘉辉的 JavaEE8 实验一：Servlet 运行在 Tomcat 9 上。</p>");
            out.println("</body></html>");
        }
    }

    @Override
    public void destroy() {
        log("[destroy] HelloServlet 即将销毁");
        super.destroy();
    }

    /** 简单转义，防止参数里的 HTML 标签被浏览器执行 */
    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
}
