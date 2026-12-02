package com.lab2.service;

import com.lab2.dao.TicketDao;
import com.lab2.entity.Ticket;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/** 工单业务层：业务校验 + 调用 DAO */
public class TicketService {

    public static final List<String> PRIORITIES = Arrays.asList("低", "中", "高");
    public static final List<String> CATEGORIES = Arrays.asList("账号问题", "支付问题", "功能咨询", "其他");

    private final TicketDao ticketDao = new TicketDao();

    public List<Ticket> listTickets() throws SQLException {
        return ticketDao.findAll();
    }

    /**
     * 新增工单。校验不通过时抛出 IllegalArgumentException，消息直接显示给用户。
     */
    public void addTicket(Ticket t) throws SQLException {
        String title = t.getTitle() == null ? "" : t.getTitle().trim();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("工单标题不能为空");
        }
        if (title.length() > 100) {
            throw new IllegalArgumentException("工单标题不能超过 100 个字");
        }
        if (!PRIORITIES.contains(t.getPriority())) {
            throw new IllegalArgumentException("优先级只能是 低 / 中 / 高");
        }
        if (!CATEGORIES.contains(t.getCategory())) {
            throw new IllegalArgumentException("请选择正确的问题分类");
        }
        if (t.getContent() != null && t.getContent().length() > 500) {
            throw new IllegalArgumentException("问题描述不能超过 500 个字");
        }
        t.setTitle(title);
        ticketDao.insert(t);
    }
}
