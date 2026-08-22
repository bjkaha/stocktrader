# docker build .

FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY src ./src

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S stocktrader && adduser -S stocktrader -G stocktrader

COPY --from=build /workspace/build/libs/stocktrader.jar app.jar
COPY entrypoint.sh /usr/local/bin/app-entrypoint.sh
# chown /app to stocktrader (not root's default from WORKDIR/COPY) so the
# non-root user below can create /app/logs for the app's log files.
RUN chmod +x /usr/local/bin/app-entrypoint.sh && \
    mkdir -p /app/logs && \
    chown -R stocktrader:stocktrader /app

USER stocktrader

EXPOSE 10001
ENTRYPOINT ["/usr/local/bin/app-entrypoint.sh"]
