#!/usr/bin/env bash
# =========================================================
# 智服 AI —— 部署后验证脚本（只用 curl，不依赖浏览器）
# 用法：bash deploy/verify.sh [BASE_URL]
#   BASE_URL 默认 http://localhost:8080/cs ，例如 bash deploy/verify.sh http://192.168.1.10:8080/cs
# 检查项：健康检查 / 数据库 / 登录页 / 静态资源 / 未登录拦截 / 演示账号登录 / 登录后首页
# 全部通过退出码 0，任一失败退出码 1（可放进 CI 或部署脚本最后一步）
# =========================================================
set -u
BASE="${1:-${BASE_URL:-http://localhost:8080/cs}}"
BASE="${BASE%/}"
USER_NAME="${VERIFY_USER:-user01}"
USER_PASS="${VERIFY_PASS:-123456}"
JAR="$(mktemp)"; trap 'rm -f "$JAR"' EXIT
PASS=0; FAIL=0

ok()   { echo "  [PASS] $*"; PASS=$((PASS+1)); }
bad()  { echo "  [FAIL] $*"; FAIL=$((FAIL+1)); }
code() { curl -s -o /dev/null -w '%{http_code}' --max-time 10 "$@"; }

echo "== 验证目标：$BASE"

# 1. 健康检查
H=$(curl -s --max-time 10 -w '\n%{http_code}' "$BASE/health.jsp")
HC=$(echo "$H" | tail -1); HB=$(echo "$H" | sed '$d')
if [[ "$HC" == "200" ]] && echo "$HB" | grep -q '"status": "UP"'; then ok "health.jsp 返回 200，status=UP"; else bad "health.jsp 返回 $HC（Tomcat 未启动 / 上下文路径不对 / 数据库连不上）"; fi
if echo "$HB" | grep -q '"status": "OK"'; then
  ok "数据库连通：$(echo "$HB" | grep -o '"mysqlVersion": "[^"]*"')，$(echo "$HB" | grep -o '"tables": [0-9]*')"
else bad "数据库检查失败：$(echo "$HB" | grep -o '"error": "[^"]*"')"; fi
echo "$HB" | grep -o '"server": "[^"]*"' | sed 's/^/        /'

# 2. 登录页
C=$(code "$BASE/login.action"); [[ "$C" == "200" ]] && ok "登录页 /login.action 返回 200" || bad "登录页返回 $C"

# 3. 静态资源（WAR 已解压、/static 被 Struts 排除）
C=$(code "$BASE/static/css/app.css"); [[ "$C" == "200" ]] && ok "静态资源 /static/css/app.css 返回 200" || bad "静态资源返回 $C"

# 4. 未登录访问受保护页面应被拦截（302 跳转到登录页）
LOC=$(curl -s -o /dev/null -w '%{http_code} %{redirect_url}' --max-time 10 "$BASE/user/home.action")
[[ "$LOC" == 302*login* ]] && ok "未登录访问 /user/home.action 被拦截：$LOC" || bad "未登录拦截异常：$LOC"

# 5. 演示账号登录
LOC=$(curl -s -c "$JAR" -b "$JAR" -o /dev/null -w '%{http_code} %{redirect_url}' --max-time 10 \
      --data-urlencode "username=$USER_NAME" --data-urlencode "password=$USER_PASS" "$BASE/login.action")
[[ "$LOC" == 302*home* ]] && ok "账号 $USER_NAME 登录成功，跳转：${LOC#302 }" || bad "登录失败：$LOC"

# 6. 登录后访问首页
C=$(code -b "$JAR" "$BASE/user/home.action"); [[ "$C" == "200" ]] && ok "登录后 /user/home.action 返回 200" || bad "登录后首页返回 $C"

echo "== 结果：通过 $PASS 项，失败 $FAIL 项"
[[ $FAIL -eq 0 ]]
