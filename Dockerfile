# ============================================
# MyBlog Spring Boot 应用 Docker 镜像
# ============================================

# 第一阶段：构建阶段（使用Maven）
FROM maven:3.9-eclipse-temurin-17 AS builder

# 设置工作目录
WORKDIR /app

# 复制pom.xml和源码
COPY pom.xml .
COPY src ./src

# 编译打包（跳过测试加快速度）
RUN mvn clean package -DskipTests -q

# ============================================
# 第二阶段：运行阶段（使用轻量级JRE）
# ============================================
FROM eclipse-temurin:17-jre-alpine

# 设置时区为上海
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建应用用户（安全最佳实践）
RUN addgroup -S myblog && adduser -S myblog -G myblog

# 设置工作目录
WORKDIR /app

# 从builder阶段复制jar包
COPY --from=builder /app/target/*.jar app.jar

# 修改文件所有者
RUN chown -R myblog:myblog /app

# 切换到非root用户
USER myblog

# 暴露端口
EXPOSE 8080

# JVM参数优化（适合2核2G-4核4G服务器）
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
