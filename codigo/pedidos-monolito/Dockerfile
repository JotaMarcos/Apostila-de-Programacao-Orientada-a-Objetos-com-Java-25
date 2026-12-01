# Imagem de execução (o JAR é produzido pelo pipeline: mvn verify)
FROM eclipse-temurin:25-jre-alpine AS extracao
WORKDIR /build
COPY target/pedidos-monolito-*.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extraido

FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S app && adduser -S app -G app
USER app
WORKDIR /app
# Camadas da menos para a mais volátil: melhor aproveitamento de cache
COPY --from=extracao /build/extraido/dependencies/ ./
COPY --from=extracao /build/extraido/spring-boot-loader/ ./
COPY --from=extracao /build/extraido/snapshot-dependencies/ ./
COPY --from=extracao /build/extraido/application/ ./
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseCompactObjectHeaders"
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=3s --retries=5 CMD wget -qO- http://localhost:8080/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
