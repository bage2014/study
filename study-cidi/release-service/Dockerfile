# ---------- 构建阶段 ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- 运行阶段 ----------
# 需要 docker CLI（通过挂载 docker.sock 操作宿主机容器）与 git（拉取 GitLab 代码）
FROM eclipse-temurin:17-jre-alpine
RUN apk add --no-cache docker-cli docker-cli-compose git bash curl tzdata
ENV TZ=Asia/Shanghai \
    CIDI_TEMPLATE_DIR=/app/config/templates
WORKDIR /app
COPY --from=build /build/target/release-service.jar app.jar
EXPOSE 8090
HEALTHCHECK --interval=15s --timeout=3s --start-period=40s --retries=3 \
    CMD wget -qO- http://127.0.0.1:8090/api/health >/dev/null || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
