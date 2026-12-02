package com.lab3.entity;

import java.util.Date;

/** 工单实体，对应 ticket 表。createTime 用 java.util.Date，便于 JSTL fmt:formatDate 格式化 */
public class Ticket {
    private Long id;
    private String title;
    private String category;
    private String priority;
    private String content;
    private Date createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
