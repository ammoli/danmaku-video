FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /build

COPY pom.xml .
COPY danmaku-common/pom.xml danmaku-common/
COPY danmaku-user/pom.xml danmaku-user/

RUN mvn dependency:go-offline -f pom.xml

COPY danmaku-common danmaku-common/
COPY danmaku-user danmaku-user/

RUN mvn clean package -pl danmaku-user -am -DskipTests

FROM eclipse-temurin:17-jre-jammy

LABEL maintainer="danmaku"
LABEL description="Danmaku User Service"

WORKDIR /app

COPY --from=builder /build/danmaku-user/target/*.jar app.jar

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms256m -Xmx512m"

EXPOSE 8081 20881 22221

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
