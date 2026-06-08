FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

COPY pom.xml .
COPY danmaku-common/pom.xml danmaku-common/
COPY danmaku-video/pom.xml danmaku-video/

RUN mvn dependency:go-offline -f pom.xml

COPY danmaku-common danmaku-common/
COPY danmaku-video danmaku-video/

RUN mvn clean package -pl danmaku-video -am -DskipTests

FROM eclipse-temurin:17-jre-jammy

LABEL maintainer="danmaku"
LABEL description="Danmaku Video Service"

WORKDIR /app

COPY --from=builder /build/danmaku-video/target/*.jar app.jar

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms256m -Xmx512m"

EXPOSE 8082 20882 22222

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
