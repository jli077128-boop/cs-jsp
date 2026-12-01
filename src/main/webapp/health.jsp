<%@ page contentType="application/json;charset=UTF-8" pageEncoding="UTF-8" session="false"
         import="com.kmu.cs.util.HealthCheck,com.google.gson.GsonBuilder,java.util.Map" %><%--
  部署后健康检查（无需登录）：curl http://<host>:8080/cs/health.jsp
  数据库正常返回 200 + "status":"UP"，数据库连不上返回 503 + "status":"DOWN"。
--%><%
    Map<String, Object> h = HealthCheck.check(application);
    if (!HealthCheck.isUp(h)) response.setStatus(503);
    response.setHeader("Cache-Control", "no-store");
    out.print(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(h));
%>
