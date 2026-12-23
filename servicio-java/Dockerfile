FROM maven:3.9-eclipse-temurin-25 AS construccion
WORKDIR /app
COPY pom.xml .
COPY src/main src/main
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=construccion /app/target/servicio.jar .
USER 1000
EXPOSE 8080
CMD ["java", "-jar", "servicio.jar"]
