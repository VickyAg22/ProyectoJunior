# Etapa 1: compilar el proyecto con Maven y Java 17
FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# Etapa 2: ejecutar solo el resultado, con una imagen más liviana
FROM eclipse-temurin:17-jre
WORKDIR /app

# Usuario sin privilegios y carpeta donde se guardan los archivos subidos
RUN useradd --system --create-home appuser \
    && mkdir -p /data/uploads \
    && chown appuser /data/uploads

COPY --from=compilacion /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]