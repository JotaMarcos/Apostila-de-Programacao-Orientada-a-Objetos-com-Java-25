# Imagem de execução do formato fast-jar do Quarkus (gerado por mvn verify)
FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
COPY --chown=app:app target/quarkus-app/lib/ ./lib/
COPY --chown=app:app target/quarkus-app/*.jar ./
COPY --chown=app:app target/quarkus-app/app/ ./app/
COPY --chown=app:app target/quarkus-app/quarkus/ ./quarkus/
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseCompactObjectHeaders"
EXPOSE 8081
HEALTHCHECK --interval=15s --timeout=3s --retries=5 CMD wget -qO- http://localhost:8081/q/health/ready || exit 1
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]
