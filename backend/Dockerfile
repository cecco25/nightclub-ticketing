FROM eclipse-temurin:25 AS deps
WORKDIR /build
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

FROM deps AS build
COPY src/ src/
RUN ./mvnw package -B -DskipTests

FROM eclipse-temurin:25-jre-alpine
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build --chown=spring:spring /build/target/*.jar app.jar
USER spring:spring
EXPOSE 9090
ENTRYPOINT ["java", "-jar", "/app.jar"]
