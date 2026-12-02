package com.lab3.controller;

import com.lab3.entity.Ticket;
import com.lab3.exception.BizException;
import com.lab3.service.TicketService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 工单控制器（受保护，由 LoginFilter 校验登录）。编码由 EncodingFilter 统一处理 */
@WebServlet("/ticket")
public class TicketServlet extends HttpServlet {

    private static final String VIEW_LIST = "/WEB-INF/jsp/ticket_list.jsp";
    private static final String VIEW_FORM = "/WEB-INF/jsp/ticket_form.jsp";
    private final TicketService ticketService = new TicketService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("add".equals(req.getParameter("action"))) {
            forwardForm(req, resp);
            return;
        }
        req.setAttribute("tickets", ticketService.listTickets());   // DaoException 交给 web.xml error-page
        req.getRequestDispatcher(VIEW_LIST).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Ticket t = new Ticket();
        t.setTitle(req.getParameter("title"));
        t.setCategory(req.getParameter("category"));
        t.setPriority(req.getParameter("priority"));
        t.setContent(req.getParameter("content"));
        try {
            ticketService.addTicket(t);
            resp.sendRedirect(req.getContextPath() + "/ticket?msg=added");
        } catch (BizException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("ticket", t);
            forwardForm(req, resp);
        }
    }

    private void forwardForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", TicketService.CATEGORIES);
        req.setAttribute("priorities", TicketService.PRIORITIES);
        req.getRequestDispatcher(VIEW_FORM).forward(req, resp);
    }
}
