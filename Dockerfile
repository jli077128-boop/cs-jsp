# =========================================================
# 智服 AI —— Docker 镜像（多阶段构建）
#   阶段 1：Maven + JDK 11 打包 war
#   阶段 2：官方 Tomcat 9 + JDK 11 运行（javax.*，不能换成 tomcat:10/11）
# 数据库连接通过环境变量 CS_DB_URL / CS_DB_USER / CS_DB_PASSWORD 注入，见 docker-compose.yml
# =========================================================
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /src
# 先只拷 pom.xml 下载依赖，利用镜像层缓存
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q clean package -DskipTests

FROM tomcat:9.0-jdk11
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai"
# 去掉镜像自带的示例应用，war 名 cs.war → 上下文路径 /cs
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /src/target/cs.war /usr/local/tomcat/webapps/cs.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
