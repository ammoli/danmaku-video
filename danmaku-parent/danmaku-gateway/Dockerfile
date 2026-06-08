FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

COPY pom.xml .
COPY danmaku-common/pom.xml danmaku-common/
COPY danmaku-gateway/pom.xml danmaku-gateway/

RUN mvn dependency:go-offline -f pom.xml

COPY danmaku-common danmaku-common/
COPY danmaku-gateway danmaku-gateway/

RUN mvn clean package -pl danmaku-gateway -am -DskipTests

FROM eclipse-temurin:17-jre-jammy

LABEL maintainer="danmaku"
LABEL description="Danmaku Gateway Service"

WORKDIR /app

COPY --from=builder /build/danmaku-gateway/target/*.jar app.jar

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms256m -Xmx512m"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
