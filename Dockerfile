FROM eclipse-temurin:17-jre-slim
RUN apt-get update && \
    apt-get dist-upgrade -y --no-install-recommends && \
    apt-get clean && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY AfiliacionesApp-0.0.1-SNAPSHOT.jar .
EXPOSE 8081
USER 1001:1001
CMD ["java","-Xms512m", "-Xmx1g","-jar","AfiliacionesApp-0.0.1-SNAPSHOT.jar"]