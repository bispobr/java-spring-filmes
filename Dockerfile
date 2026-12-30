FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

RUN groupadd --system app && useradd --system --gid app --home-dir /app app

COPY --chown=app:app target/filme-0.0.1-SNAPSHOT.jar /app/filme.jar

USER app:app

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/filme.jar"]
