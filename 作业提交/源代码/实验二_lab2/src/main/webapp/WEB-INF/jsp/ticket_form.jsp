<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.lab2.entity.Ticket, com.lab2.service.TicketService" %>
<%
    Ticket t = (Ticket) request.getAttribute("ticket");
    String title = (t == null || t.getTitle() == null) ? "" : t.getTitle();
    String cat = t == null ? "" : t.getCategory();
    String pri = (t == null || t.getPriority() == null) ? "中" : t.getPriority();
    String content = (t == null || t.getContent() == null) ? "" : t.getContent();
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>新建工单 - 智服AI</title>
<%@ include file="style.jspf" %></head>
<body>
<h2>智服 AI · 新建客服工单</h2>
<div class="sub">实验二：新增表单（POST /ticket）</div>
<% if (error != null) { %>
  <div class="err">提交失败：<%= error %></div>
<% } %>
<form method="post" action="<%= request.getContextPath() %>/ticket">
  <div><label>工单标题</label><input type="text" name="title" value="<%= title %>" placeholder="一句话描述问题（必填，≤100字）"></div>
  <div><label>问题分类</label><select name="category">
  <% for (String c : TicketService.CATEGORIES) { %>
    <option value="<%= c %>" <%= c.equals(cat) ? "selected" : "" %>><%= c %></option>
  <% } %>
  </select></div>
  <div><label>优先级</label>
  <% for (String p : TicketService.PRIORITIES) { %>
    <input type="radio" name="priority" value="<%= p %>" <%= p.equals(pri) ? "checked" : "" %>> <%= p %>
  <% } %>
  </div>
  <div><label>问题描述</label><textarea name="content" rows="4"><%= content %></textarea></div>
  <div><label></label><button type="submit">提交工单</button>
    <a href="<%= request.getContextPath() %>/ticket">返回列表</a></div>
</form>
</body></html>
