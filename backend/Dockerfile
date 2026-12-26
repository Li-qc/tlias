# 多阶段构建：先用 Maven 从源码打包，再用精简 JRE 镜像运行
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
# 先复制 pom.xml 下载依赖，利用 Docker 层缓存
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre
ENV LANG=C.UTF-8
ENV TZ=Asia/Shanghai
# 阿里云 OSS、JWT 等敏感配置不写进镜像，运行时由 docker-compose.yml 从环境变量注入
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
