FROM maven:3.9-eclipse-temurin-21

WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

COPY serenity.properties .

CMD ["mvn", "clean", "verify", "-Denvironment=docker"]