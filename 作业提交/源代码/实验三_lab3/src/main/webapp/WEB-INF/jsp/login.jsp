<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>登录 - 智服AI</title>
<%@ include file="style.jspf" %></head>
<body>
<div class="login">
  <h2>智服 AI · 用户登录</h2>
  <div class="sub">实验三：HttpSession 登录示例</div>
  <c:if test="${not empty param.redirect}">
    <div class="err">请先登录后再访问：<c:out value="${param.redirect}"/></div>
  </c:if>
  <c:if test="${param.logout == '1'}">
    <div class="msg">您已安全退出（Session 已销毁）。</div>
  </c:if>
  <c:if test="${not empty error}">
    <div class="err"><c:out value="${error}"/></div>
  </c:if>
  <form method="post" action="${pageContext.request.contextPath}/login">
    <input type="hidden" name="redirect" value="<c:out value='${param.redirect}'/>">
    <div><label>用户名</label><input type="text" name="username" value="<c:out value='${param.username}'/>"></div>
    <div><label>密码</label><input type="password" name="password"></div>
    <div><label></label><button type="submit">登 录</button></div>
  </form>
</div>
</body></html>
