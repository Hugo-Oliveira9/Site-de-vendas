# Etapa 1: Build do JAR
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src ./src
RUN ./mvnw package -DskipTests -B

# Etapa 2: Imagem final enxuta de produção
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN groupadd --system metalnexo && useradd --system --gid metalnexo metalnexo \
    && mkdir -p /app/uploads \
    && chown -R metalnexo:metalnexo /app

COPY --from=build --chown=metalnexo:metalnexo /workspace/target/*.jar /app/app.jar

USER metalnexo

ENV SPRING_PROFILES_ACTIVE=prod
ENV PORT=8080
ENV METALNEXO_UPLOADS_DIR=/app/uploads

EXPOSE 8080
VOLUME ["/app/uploads"]

HEALTHCHECK --interval=30s --timeout=5s --start-period=25s --retries=3 \
  CMD curl -fsS http://localhost:${PORT}/actuator/health || exit 1

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
