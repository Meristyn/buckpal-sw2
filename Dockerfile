FROM eclipse-temurin:17-jre

RUN groupadd --system appgroup && useradd --system --gid appgroup appuser

WORKDIR /app

COPY --chown=appuser:appgroup build/libs/buckpal.jar /app/buckpal.jar

ENV SPRING_PROFILES_ACTIVE=demo

EXPOSE 8080

USER appuser

ENTRYPOINT ["java", "-jar", "/app/buckpal.jar"]
