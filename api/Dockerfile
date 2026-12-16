FROM gradle:9-jdk21 AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/home/gradle/.gradle gradle bootJar -q --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /src/build/libs/*-SNAPSHOT.jar /app/api.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/api.jar"]
