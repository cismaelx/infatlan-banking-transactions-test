# Etapa 1: compilación
FROM maven:3.9.11-eclipse-temurin-17 AS build

WORKDIR /app

# Se copia primero el pom para aprovechar la caché de dependencias
COPY pom.xml .

RUN mvn dependency:go-offline -B

# Se copia el código fuente
COPY src ./src

# Se genera el archivo JAR
RUN mvn clean package -DskipTests -B


# Etapa 2: ejecución
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Se crea un usuario sin privilegios
RUN addgroup -S spring && adduser -S spring -G spring

# Se copa el JAR generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

RUN chown spring:spring app.jar

USER spring:spring

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]