# Stage 1: Build
FROM eclipse-temurin:17-jdk-jammy as builder

WORKDIR /app

# Copiar archivos de configuración de Maven
COPY pom.xml .
COPY src ./src

# Hacer el build y generar el JAR
RUN ./mvnw clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-jammy

RUN apt-get update \
 && apt-get dist-upgrade -y --no-install-recommends \
 && apt-get clean && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copiar el JAR desde el stage de build
COPY --from=builder /app/target/AfiliacionesApp-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8081
USER 1001:1001
CMD ["java","-Xms512m", "-Xmx1g","-jar","app.jar"]