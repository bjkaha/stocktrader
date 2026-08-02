# Build context must be the repository root (needs settings.gradle and stocktrader-domain).
# docker build -f stocktrader-app/Dockerfile .

FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY stocktrader-domain ./stocktrader-domain
COPY stocktrader-app ./stocktrader-app

RUN ./gradlew :stocktrader-app:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S stocktrader && adduser -S stocktrader -G stocktrader
USER stocktrader

COPY --from=build /workspace/stocktrader-app/build/libs/stocktrader-app.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
