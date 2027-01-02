# Foundry Boot 管理平台 - 运行环境
FROM eclipse-temurin:21-jre-alpine

LABEL maintainer="Foundry" description="Foundry Boot multi-language admin scaffold"

ENV TZ=Asia/Shanghai \
    FOUNDRY_UPLOAD_PATH=/app/upload \
    FOUNDRY_LOG_PATH=/app/logs \
    SERVER_PORT=8080

RUN mkdir -p /app/upload /app/logs \
    && ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone \
    && addgroup -S app && adduser -S -G app app

WORKDIR /app

# 构建后把 foundry-boot-starter/target/foundry-boot-starter.jar 复制到 build context 即可
ARG JAR_FILE=foundry-boot-starter/target/foundry-boot-starter.jar
COPY ${JAR_FILE} app.jar

RUN chown -R app:app /app

# 非 root 运行
USER app

EXPOSE 8080

# 容器健康检查（依赖 Actuator /actuator/health）
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://127.0.0.1:${SERVER_PORT}/actuator/health || exit 1

# JVM 参数（JDK21 + G1GC + 容器友好 + OOM 退出交由编排重启）
ENTRYPOINT ["sh", "-c", "exec java \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:InitialRAMPercentage=70 \
  -XX:MaxRAMPercentage=70 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/app/upload/heapdump.hprof \
  -XX:+ExitOnOutOfMemoryError \
  -XX:+DisableExplicitGC \
  -Djava.security.egd=file:/dev/./urandom \
  -Duser.timezone=Asia/Shanghai \
  -jar /app/app.jar"]
