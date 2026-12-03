FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /build
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw
COPY src/ src/
RUN sh ./mvnw -B -DskipTests package && \
    set -- target/*.jar && test "$#" -eq 1 && cp "$1" /tmp/app.jar

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /tmp/app.jar /app/app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "/app/app.jar"]