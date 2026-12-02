package com.lab2.servlet;

import com.lab2.entity.Ticket;
import com.lab2.service.TicketService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** 控制层：/ticket 列表，/ticket?action=add 新增表单，POST /ticket 提交新增 */
@WebServlet("/ticket")
public class TicketServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if ("add".equals(action)) {
            req.getRequestDispatcher("/WEB-INF/jsp/ticket_form.jsp").forward(req, resp);
            return;
        }
        try {
            req.setAttribute("tickets", ticketService.listTickets());
        } catch (SQLException e) {
            throw new ServletException("查询工单失败", e);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/ticket_list.jsp").forward(req, resp);   // 转发
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");                // 必须在 getParameter 之前
        Ticket t = new Ticket();
        t.setTitle(req.getParameter("title"));
        t.setCategory(req.getParameter("category"));
        t.setPriority(req.getParameter("priority"));
        t.setContent(req.getParameter("content"));
        try {
            ticketService.addTicket(t);
            resp.sendRedirect(req.getContextPath() + "/ticket?msg=added");      // 重定向，避免刷新重复提交
        } catch (IllegalArgumentException e) {           // 业务校验失败：回到表单并回显
            req.setAttribute("error", e.getMessage());
            req.setAttribute("ticket", t);
            req.getRequestDispatcher("/WEB-INF/jsp/ticket_form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("新增工单失败", e);
        }
    }
}
