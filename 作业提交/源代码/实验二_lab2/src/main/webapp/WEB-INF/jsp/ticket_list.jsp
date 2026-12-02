<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.lab2.entity.Ticket, java.time.format.DateTimeFormatter" %>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>工单列表 - 智服AI</title>
<%@ include file="style.jspf" %></head>
<body>
<h2>智服 AI · 客服工单列表</h2>
<div class="sub">实验二：Servlet → Service → DAO → MySQL → JSP</div>
<% if ("added".equals(request.getParameter("msg"))) { %>
  <div class="msg">工单提交成功！</div>
<% } %>
<p><a class="btn" href="<%= request.getContextPath() %>/ticket?action=add">+ 新建工单</a></p>
<table>
  <tr><th>编号</th><th>标题</th><th>分类</th><th>优先级</th><th>问题描述</th><th>创建时间</th></tr>
<%
    List<Ticket> tickets = (List<Ticket>) request.getAttribute("tickets");
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    if (tickets == null || tickets.isEmpty()) {
%>
  <tr><td colspan="6">暂无工单</td></tr>
<%
    } else {
        for (Ticket t : tickets) {
%>
  <tr>
    <td><%= t.getId() %></td>
    <td><%= t.getTitle() %></td>
    <td><%= t.getCategory() %></td>
    <td class="p-<%= t.getPriority() %>"><%= t.getPriority() %></td>
    <td><%= t.getContent() == null ? "" : t.getContent() %></td>
    <td><%= t.getCreateTime() == null ? "" : t.getCreateTime().format(fmt) %></td>
  </tr>
<%
        }
    }
%>
</table>
<p class="sub">共 <%= tickets == null ? 0 : tickets.size() %> 条工单</p>
</body></html>
