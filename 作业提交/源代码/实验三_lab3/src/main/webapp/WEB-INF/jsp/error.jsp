<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html><head><meta charset="UTF-8"><title>系统错误 - 智服AI</title>
<%@ include file="style.jspf" %></head>
<body>
<h2>系统繁忙，请稍后再试</h2>
<div class="err">错误信息：<c:out value="${requestScope['javax.servlet.error.message']}"/></div>
<p class="sub">请求地址：<c:out value="${requestScope['javax.servlet.error.request_uri']}"/>（详细异常栈已写入服务器日志）</p>
<p><a href="${pageContext.request.contextPath}/ticket">返回列表</a></p>
</body></html>
