# DEPLOY.md —— 智服 AI（cs-jsp）从零部署指南

> 目标：一个没有参与开发的人，照着本文能在一台新的 Linux 服务器（或 Windows 电脑）上把项目跑起来并验证。
> 技术基线：**Java EE 8（`javax.*`）+ Struts 2.6.x + Tomcat 9 + JDK 11 + Maven 3.8+ + MySQL 8**。
> **不能用 Tomcat 10/10.1/11，也不能用 Struts 7**（它们是 `jakarta.*`，本项目会 404 / ClassNotFoundException）。

部署后的访问地址：`http://<服务器IP>:<端口>/cs/`，健康检查：`http://<服务器IP>:<端口>/cs/health.jsp`。
演示账号（密码都是 `123456`）：管理员 `admin`、客服 `agent01`、用户 `user01`。

---

## 0. 三种部署方式，选一种

| 方式 | 适合 | 入口 |
| --- | --- | --- |
| A. Linux 手动部署（Tomcat 9 + war） | 云服务器 / 虚拟机，想看清每一步 | 本文第 1–6 节 |
| B. Ubuntu 一键脚本 | Ubuntu 22.04/24.04 新机器，有 sudo | `sudo bash deploy/install-ubuntu.sh`（第 7 节） |
| C. Docker Compose | 装了 Docker 的机器 | `docker compose up -d --build`（第 8 节） |

---

## 1. 环境前提（方式 A）

| 组件 | 版本要求 | 检查命令 | 期望输出 |
| --- | --- | --- | --- |
| JDK | **11**（8 不行：代码按 release 11 编译） | `java -version` | `openjdk version "11.x"` |
| Maven | 3.8 及以上 | `mvn -v` | `Apache Maven 3.8+`，且 `Java version: 11.x` |
| Tomcat | **9.0.x**（推荐 9.0.80 以上） | `$CATALINA_HOME/bin/version.sh` | `Server version: Apache Tomcat/9.0.x` |
| MySQL | 8.0 / 8.4 | `mysql --version` | `Ver 8.x` |
| 端口 | 8080（Tomcat）、3306（MySQL）未被占用 | `ss -lntp \| grep -E ':8080\|:3306'` | 没有输出（或只有你自己的 MySQL） |
| git、curl | 任意 | `git --version`、`curl --version` | 有版本号 |

Ubuntu 安装示例：
```bash
sudo apt update
sudo apt install -y openjdk-11-jdk-headless maven mysql-server git curl
# Tomcat 9（不要用 apt 里的 tomcat10）
cd /opt && sudo curl -fLO https://archive.apache.org/dist/tomcat/tomcat-9/v9.0.124/bin/apache-tomcat-9.0.124.tar.gz
sudo tar -xzf apache-tomcat-9.0.124.tar.gz && sudo mv apache-tomcat-9.0.124 tomcat9
```
> 下载慢可以换成 `https://mirrors.aliyun.com/apache/tomcat/tomcat-9/` 下对应版本。

## 2. 获取代码并构建

```bash
git clone https://github.com/jli077128-boop/cs-jsp.git
cd cs-jsp
mvn -B clean package                 # 国内网络慢可加：-s deploy/maven-settings.xml（阿里云镜像）
ls -l target/cs.war                  # 约 11 MB
```
看到 `BUILD SUCCESS` 和 `Building war: .../target/cs.war` 即成功。war 文件名固定为 `cs.war`（pom 里 `finalName=cs`），所以**上下文路径是 `/cs`**。

## 3. 初始化数据库

```bash
# 1) 建库 + 建应用专用账号（不要用 root 跑应用）
sudo mysql -uroot -p <<'SQL'
CREATE DATABASE IF NOT EXISTS cs_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE USER IF NOT EXISTS 'cs'@'localhost' IDENTIFIED BY '换成你的密码';
CREATE USER IF NOT EXISTS 'cs'@'127.0.0.1' IDENTIFIED BY '换成你的密码';
GRANT ALL PRIVILEGES ON cs_db.* TO 'cs'@'localhost';
GRANT ALL PRIVILEGES ON cs_db.* TO 'cs'@'127.0.0.1';
FLUSH PRIVILEGES;
SQL

# 2) 导入表结构 + 演示数据（会 DROP 掉 cs_db 里同名的 7 张表再重建）
mysql -uroot -p --default-character-set=utf8mb4 < sql/init.sql

# 3) 检查：应有 7 张表、10 个用户
mysql -ucs -p cs_db -e "SHOW TABLES; SELECT COUNT(*) FROM sys_user;"
```

## 4. 配置数据库连接（环境变量，推荐）

应用读取顺序：**环境变量 > JVM 参数 `-Dcs.db.*` > war 内的 `dbcpconfig.properties`**。仓库里的配置文件不含密码，模板见 `src/main/resources/dbcpconfig.properties.example`。

在 Tomcat 的 `bin/setenv.sh`（没有就新建）中写：
```bash
export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64      # 改成你的 JDK 11 路径
export JAVA_OPTS="-Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai"
export CS_DB_URL='jdbc:mysql://127.0.0.1:3306/cs_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8'
export CS_DB_USER=cs
export CS_DB_PASSWORD='换成你的密码'
```
```bash
chmod 700 /opt/tomcat9/bin/setenv.sh      # 里面有密码，只给 Tomcat 运行用户读
```
Windows 用 `bin\setenv.bat`，写法 `set "CS_DB_PASSWORD=xxx"`。

## 5. 部署并启动

```bash
cp target/cs.war /opt/tomcat9/webapps/cs.war
/opt/tomcat9/bin/startup.sh
tail -n 50 /opt/tomcat9/logs/catalina.out
```
日志里应出现这几行（版本号以实际为准）：
```
Server version name:   Apache Tomcat/9.0.x
Deploying web application archive [/opt/tomcat9/webapps/cs.war]
[智服 AI] 数据库配置来源：dbcpconfig.properties + 覆盖(CS_DB_URL, CS_DB_USER, CS_DB_PASSWORD) ...
Deployment of web application archive [/opt/tomcat9/webapps/cs.war] has finished in [xxxx] ms
Server startup in [xxxx] milliseconds
```
云服务器还要在**安全组 / 防火墙放行 8080**：`sudo ufw allow 8080/tcp`，并在云控制台的安全组里添加入方向 TCP 8080。

## 6. 验证

```bash
curl -s http://localhost:8080/cs/health.jsp         # 应返回 "status": "UP"，db.status = "OK"
bash deploy/verify.sh http://localhost:8080/cs      # 7 项检查全部 [PASS]，退出码 0
```
然后用**另一台电脑或手机**浏览器打开 `http://<服务器公网IP>:8080/cs/`，用 `user01 / 123456` 登录 → 提交工单 → 换 `agent01` 登录处理 → `user01` 看到状态变化。

`verify.sh` 检查项：health.jsp=UP、数据库连通、登录页 200、静态资源 200、未登录访问被 302 拦截、演示账号能登录、登录后首页 200。

---

## 7. 方式 B：Ubuntu 一键脚本

```bash
git clone https://github.com/jli077128-boop/cs-jsp.git && cd cs-jsp
sudo CS_DB_PASSWORD='换成你的密码' bash deploy/install-ubuntu.sh            # 首次部署
sudo bash deploy/install-ubuntu.sh --reset-db                                # 同时重置演示数据
bash deploy/verify.sh http://localhost:8080/cs
```
脚本安装 OpenJDK 11、Maven、MySQL、Tomcat 9（`/opt/tomcat9`，systemd 服务 `tomcat9`），数据库账号通过 systemd `Environment=CS_DB_*` 注入。
日志 `sudo tail -f /opt/tomcat9/logs/catalina.out`，重启 `sudo systemctl restart tomcat9`。

## 8. 方式 C：Docker Compose

```bash
git clone https://github.com/jli077128-boop/cs-jsp.git && cd cs-jsp
printf 'MYSQL_ROOT_PASSWORD=换一个\nCS_DB_PASSWORD=换一个\n' > .env
docker compose up -d --build        # db: mysql:8.4（首次自动执行 sql/init.sql）；app: tomcat:9.0-jdk11
docker compose logs -f app          # 看到 Server startup in ... 即可
bash deploy/verify.sh http://localhost:8080/cs
```
- 8080 被占用：`APP_PORT=8090 docker compose up -d`，访问 `http://<IP>:8090/cs/`。
- 重置数据：`docker compose down -v`（会删除数据卷）后重新 `up`。
- 说明：作者开发环境没有 Docker，`Dockerfile` / `docker-compose.yml` 只做过静态检查（镜像标签存在、YAML 可解析）；实际验证过的是方式 A（Tomcat 9 + war）。如运行中遇到问题请提 issue。

---

## 9. 常见问题（故障分支）

### 9.1 端口冲突
现象：`startup.sh` 后访问不到，`catalina.out` 有 `java.net.BindException: Address already in use` 或 `Failed to initialize connector [Connector[HTTP/1.1-8080]]`。
排查：`ss -lntp | grep 8080`（Windows：`netstat -ano | findstr 8080`）找出占用进程。
解决：停掉占用进程；或改 `conf/server.xml` 中 `<Connector port="8080"` 为 8081，**同时**把 `<Server port="8005"` 改为 8006（同机跑两个 Tomcat 时两个端口都要不同），访问地址相应改端口。

### 9.2 数据库连接失败
现象：`health.jsp` 返回 503 / `"status": "DOWN"`，或页面 500“数据库连接失败”；日志有 `Access denied for user`、`Communications link failure`、`Unknown database 'cs_db'`。
排查顺序：
1. MySQL 是否启动：`systemctl status mysql`、`mysql -ucs -p -h127.0.0.1 cs_db -e "select 1"`；
2. `catalina.out` 中“数据库配置来源”一行：是否显示 `覆盖(CS_DB_URL, CS_DB_USER, CS_DB_PASSWORD)`，没有说明 `setenv.sh` 没生效（文件名、路径、是否 `export`）；
3. `Access denied` → 账号密码或授权主机不对（`'cs'@'localhost'` 与 `'cs'@'127.0.0.1'` 是两个账号）；
4. `Unknown database` → 没执行 `sql/init.sql`；
5. `Public Key Retrieval is not allowed` → URL 缺 `allowPublicKeyRetrieval=true`。
改完环境变量必须**重启 Tomcat**（`shutdown.sh && startup.sh`）。

### 9.3 Tomcat 版本不对
现象：部署后所有页面 404，日志有 `java.lang.ClassNotFoundException: javax.servlet.Filter` 或 `StrutsPrepareAndExecuteFilter` 无法加载。
原因：用了 Tomcat 10/10.1/11（`jakarta.servlet`）。`$CATALINA_HOME/bin/version.sh` 确认。
解决：换 Tomcat 9.0.x。**不要**按某些 AI/搜索结果的建议把代码改成 `jakarta.*` 或升级 Struts 7——这违反本项目的 Java EE 8 基线。

### 9.4 WAR 没有解压 / 没有部署
现象：`webapps/` 下只有 `cs.war` 没有 `cs/` 目录，访问 404。
排查：`catalina.out` 是否有 `Deploying web application archive [.../cs.war]`；
- 有 `SEVERE ... Error deploying` → 看后面的异常（多为 JDK 版本不对：`UnsupportedClassVersionError ... class file version 55.0` 说明运行 Tomcat 的 JDK 低于 11）；
- 没有任何 deploy 日志 → 检查 `conf/server.xml` 的 `<Host appBase="webapps" unpackWARs="true" autoDeploy="true">`，以及 Tomcat 运行用户对 `webapps/` 是否有写权限（`chown -R tomcat:tomcat /opt/tomcat9`）；
- war 拷贝了一半 Tomcat 就开始部署 → 先停 Tomcat 再拷 war，或删掉 `webapps/cs` 目录后重启。

### 9.5 上下文路径错误
现象：`http://IP:8080/` 能打开 Tomcat 首页，但 `/cs/` 404；或者登录后 CSS 丢失。
原因与解决：
- 上下文路径由 **war 文件名**决定：`cs.war` → `/cs`，`cs-jsp-1.0.0.war` → `/cs-jsp-1.0.0`。请用 `mvn package` 生成的 `target/cs.war`，不要改名；
- IDEA 部署时 `Application context` 必须填 `/cs`；
- 想部署在根路径：把 war 改名为 `ROOT.war`（先删掉自带的 `webapps/ROOT`），访问地址变为 `http://IP:8080/`，`verify.sh` 的参数相应改为 `http://IP:8080`。

### 9.6 时间相差 8 小时
现象：工单提交时间比北京时间早 8 小时（云服务器默认 UTC）。
解决：`JAVA_OPTS` 加 `-Duser.timezone=Asia/Shanghai`（setenv.sh / systemd / Dockerfile 都已写好），重启 Tomcat。

### 9.7 中文乱码
导入 SQL 时加 `--default-character-set=utf8mb4`；JDBC URL 带 `characterEncoding=utf8`；`JAVA_OPTS` 带 `-Dfile.encoding=UTF-8`。

### 9.8 外网访问不到
本机 `curl http://localhost:8080/cs/health.jsp` 正常但手机打不开：检查云安全组入方向 8080、`ufw status`、以及访问的是公网 IP 而不是 `172.x/10.x` 内网 IP。

---

## 10. 停止与更新

```bash
/opt/tomcat9/bin/shutdown.sh
git pull && mvn -B clean package
rm -rf /opt/tomcat9/webapps/cs /opt/tomcat9/webapps/cs.war
cp target/cs.war /opt/tomcat9/webapps/ && /opt/tomcat9/bin/startup.sh
bash deploy/verify.sh http://localhost:8080/cs
```
