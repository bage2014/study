# 由发布平台生成，请勿手工修改
# 项目栈目录（宿主机）：{{HOST_STACK_DIR}}
services:
  app-blue:
    image: "{{IMAGE_BLUE}}"
    environment:
      APP_ENV: "{{ENV}}"
      RELEASE_VERSION: "{{TAG_BLUE}}"
      TZ: Asia/Shanghai
      JAVA_OPTS: "-XX:MaxRAMPercentage=75 -XX:+UseG1GC -Dfile.encoding=UTF-8"
    healthcheck:
      test: ["CMD-SHELL", "wget -qO- http://127.0.0.1:8080{{SMOKE_PATH}} >/dev/null 2>&1 || curl -fsS http://127.0.0.1:8080{{SMOKE_PATH}} >/dev/null 2>&1 || nc -z 127.0.0.1 8080"]
      interval: 10s
      timeout: 3s
      retries: 3
      start_period: 60s
    deploy:
      resources:
        limits:
          cpus: "2"
          memory: 1g
    logging:
      driver: json-file
      options:
        max-size: "100m"
        max-file: "3"
    restart: unless-stopped
    networks:
      - edge

  app-green:
    image: "{{IMAGE_GREEN}}"
    environment:
      APP_ENV: "{{ENV}}"
      RELEASE_VERSION: "{{TAG_GREEN}}"
      TZ: Asia/Shanghai
      JAVA_OPTS: "-XX:MaxRAMPercentage=75 -XX:+UseG1GC -Dfile.encoding=UTF-8"
    healthcheck:
      test: ["CMD-SHELL", "wget -qO- http://127.0.0.1:8080{{SMOKE_PATH}} >/dev/null 2>&1 || curl -fsS http://127.0.0.1:8080{{SMOKE_PATH}} >/dev/null 2>&1 || nc -z 127.0.0.1 8080"]
      interval: 10s
      timeout: 3s
      retries: 3
      start_period: 60s
    deploy:
      resources:
        limits:
          cpus: "2"
          memory: 1g
    logging:
      driver: json-file
      options:
        max-size: "100m"
        max-file: "3"
    restart: unless-stopped
    networks:
      - edge

  nginx:
    image: nginx:1.27.5-alpine
    ports:
      - "{{EDGE_PORT}}:80"
    volumes:
      - "{{HOST_STACK_DIR}}/nginx/conf.d:/etc/nginx/conf.d:rw"
    depends_on:
      - app-blue
      - app-green
    healthcheck:
      test: ["CMD", "wget", "-qO-", "http://127.0.0.1/healthz"]
      interval: 10s
      timeout: 3s
      retries: 3
    logging:
      driver: json-file
      options:
        max-size: "100m"
        max-file: "3"
    restart: unless-stopped
    networks:
      - edge

networks:
  edge:
    driver: bridge
