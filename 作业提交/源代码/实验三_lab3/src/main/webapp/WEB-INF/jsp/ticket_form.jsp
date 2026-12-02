<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>新建工单 - 智服AI</title>
<%@ include file="style.jspf" %></head>
<body>
<%@ include file="header.jspf" %>
<h2>新建客服工单</h2>
<div class="sub">实验三：JSTL/EL 改造后的表单页</div>
<c:if test="${not empty error}">
  <div class="err">提交失败：<c:out value="${error}"/></div>
</c:if>
<c:set var="pri" value="${empty ticket.priority ? '中' : ticket.priority}"/>
<form method="post" action="${pageContext.request.contextPath}/ticket">
  <div><label>工单标题</label><input type="text" name="title" value="<c:out value='${ticket.title}'/>" placeholder="一句话描述问题（必填，≤100字）"></div>
  <div><label>问题分类</label><select name="category">
    <c:forEach items="${categories}" var="c">
      <option value="${c}" ${c == ticket.category ? 'selected' : ''}>${c}</option>
    </c:forEach>
  </select></div>
  <div><label>优先级</label>
    <c:forEach items="${priorities}" var="p">
      <input type="radio" name="priority" value="${p}" ${p == pri ? 'checked' : ''}> ${p}
    </c:forEach>
  </div>
  <div><label>问题描述</label><textarea name="content" rows="4"><c:out value="${ticket.content}"/></textarea></div>
  <div><label></label><button type="submit">提交工单</button>
    <a href="${pageContext.request.contextPath}/ticket">返回列表</a></div>
</form>
</body></html>
