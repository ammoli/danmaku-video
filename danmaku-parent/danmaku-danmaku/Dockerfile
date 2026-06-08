FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

COPY pom.xml .
COPY danmaku-common/pom.xml danmaku-common/
COPY danmaku-danmaku/pom.xml danmaku-danmaku/

RUN mvn dependency:go-offline -f pom.xml

COPY danmaku-common danmaku-common/
COPY danmaku-danmaku danmaku-danmaku/

RUN mvn clean package -pl danmaku-danmaku -am -DskipTests

FROM eclipse-temurin:17-jre-jammy

LABEL maintainer="danmaku"
LABEL description="Danmaku Danmaku Service (WebSocket)"

WORKDIR /app

COPY --from=builder /build/danmaku-danmaku/target/*.jar app.jar

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms256m -Xmx512m"

EXPOSE 8083 20883 22223

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
