package com.lab3.service;

import com.lab3.dao.TicketDao;
import com.lab3.entity.Ticket;
import com.lab3.exception.BizException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** 工单业务层：业务校验统一抛 BizException */
public class TicketService {

    public static final List<String> PRIORITIES = Collections.unmodifiableList(Arrays.asList("低", "中", "高"));
    public static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList("账号问题", "支付问题", "功能咨询", "其他"));
    private static final int TITLE_MAX = 100;
    private static final int CONTENT_MAX = 500;

    private final TicketDao ticketDao = new TicketDao();

    public List<Ticket> listTickets() {
        return ticketDao.findAll();
    }

    public void addTicket(Ticket t) {
        String title = t.getTitle() == null ? "" : t.getTitle().trim();
        if (title.isEmpty()) {
            throw new BizException("工单标题不能为空");
        }
        if (title.length() > TITLE_MAX) {
            throw new BizException("工单标题不能超过 " + TITLE_MAX + " 个字");
        }
        if (!PRIORITIES.contains(t.getPriority())) {
            throw new BizException("优先级只能是 低 / 中 / 高");
        }
        if (!CATEGORIES.contains(t.getCategory())) {
            throw new BizException("请选择正确的问题分类");
        }
        if (t.getContent() != null && t.getContent().length() > CONTENT_MAX) {
            throw new BizException("问题描述不能超过 " + CONTENT_MAX + " 个字");
        }
        t.setTitle(title);
        ticketDao.insert(t);
    }
}
