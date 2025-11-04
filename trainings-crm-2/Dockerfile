FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY pom.xml .
COPY lombok.config .
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /app/target/trainings-crm-1.0-SNAPSHOT.jar /app/trainings-crm.jar

EXPOSE 8080 9080
ENTRYPOINT ["java","-jar","/app/trainings-crm.jar"]
