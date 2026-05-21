# Etapa 1: Compilar backend con Maven
FROM maven:3.9.4-eclipse-temurin-17 AS backend-build

WORKDIR /app

# Copiar pom.xml y descargar dependencias
COPY pom.xml .
RUN mvn dependency:resolve

# Copiar código fuente y compilar
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Compilar frontend con Node.js
FROM node:18-alpine AS frontend-build

WORKDIR /frontend

# Copiar archivos de frontend
COPY frontend/package*.json ./
RUN npm ci

COPY frontend .
RUN npm run build

# Etapa 3: Imagen final con Java
FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Copiar JAR compilado desde la primera etapa
COPY --from=backend-build /app/target/*.jar app.jar

# Copiar archivos estáticos del frontend (opcional, si se sirven desde Spring Boot)
RUN mkdir -p src/main/resources/public
COPY --from=frontend-build /frontend/dist src/main/resources/public

# Exponer puertos
EXPOSE 8080

# Punto de entrada
ENTRYPOINT ["java", "-jar", "app.jar"]
