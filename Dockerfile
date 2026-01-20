# 多階段建置 - 建置階段
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# 複製 Maven 配置檔
COPY pom.xml .

# 下載依賴（利用 Docker 快取）
RUN mvn dependency:go-offline -B

# 複製原始碼
COPY src src

# 建置應用程式
RUN mvn clean package -DskipTests -B

# 執行階段
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# 安裝必要工具
RUN apk add --no-cache curl tzdata && \
    cp /usr/share/zoneinfo/Asia/Taipei /etc/localtime && \
    echo "Asia/Taipei" > /etc/timezone

# 建立非 root 使用者
RUN addgroup -g 1000 spring && adduser -u 1000 -G spring -s /bin/sh -D spring

# 複製建置產物
COPY --from=builder /app/target/*.jar app.jar

# 建立日誌目錄
RUN mkdir -p /app/logs && chown -R spring:spring /app

USER spring

# 設定 JVM 參數
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

# 暴露埠號
EXPOSE 8009

# 健康檢查
HEALTHCHECK --interval=30s --timeout=10s --retries=3 --start-period=60s \
    CMD curl -f http://localhost:8009/actuator/health || exit 1

# 啟動應用程式
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
