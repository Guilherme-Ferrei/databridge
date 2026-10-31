FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S databridge && adduser -S databridge -G databridge
WORKDIR /app
COPY --from=build /workspace/target/databridge-backend-*.jar app.jar
RUN mkdir -p /demo && chown -R databridge:databridge /app /demo
USER databridge
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75","-jar","/app/app.jar"]

