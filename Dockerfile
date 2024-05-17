# Establecer la imagen base de Java
FROM openjdk:17

# Establecer el directorio de trabajo dentro del contenedor
WORKDIR /app

# Copiar el archivo JAR del proyecto al contenedor
COPY AfiliacionesApp-0.0.1-SNAPSHOT.jar .
EXPOSE 8081

# Comando para ejecutar la aplicación Spring Boot  cuando se inicie el contenedor
CMD ["java", "-jar", "AfiliacionesApp-0.0.1-SNAPSHOT.jar"] 