<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>工单列表 - 智服AI</title>
<%@ include file="style.jspf" %></head>
<body>
<%@ include file="header.jspf" %>
<h2>客服工单列表</h2>
<div class="sub">实验三：JSTL/EL 改造后的列表页（无 Java 脚本片段）</div>

<c:if test="${param.msg == 'added'}">
  <div class="msg">工单提交成功！</div>
</c:if>

<p><a class="btn" href="${pageContext.request.contextPath}/ticket?action=add">+ 新建工单</a></p>
<table>
  <tr><th>编号</th><th>标题</th><th>分类</th><th>优先级</th><th>问题描述</th><th>创建时间</th></tr>
  <c:choose>
    <c:when test="${empty tickets}">
      <tr><td colspan="6">暂无工单</td></tr>
    </c:when>
    <c:otherwise>
      <c:forEach items="${tickets}" var="t">
        <tr>
          <td>${t.id}</td>
          <td><c:out value="${t.title}"/></td>
          <td><c:out value="${t.category}"/></td>
          <td>
            <c:choose>
              <c:when test="${t.priority == '高'}"><span class="tag tag-high">高</span></c:when>
              <c:when test="${t.priority == '中'}"><span class="tag tag-mid">中</span></c:when>
              <c:otherwise><span class="tag tag-low">低</span></c:otherwise>
            </c:choose>
          </td>
          <td><c:out value="${t.content}" default=""/></td>
          <td><fmt:formatDate value="${t.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
        </tr>
      </c:forEach>
    </c:otherwise>
  </c:choose>
</table>
<p class="sub">共 ${fn:length(tickets)} 条工单</p>
</body></html>
