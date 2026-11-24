FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY .mvn .mvn
COPY mvnw .
COPY pom.xml .

RUN chmod +x mvnw

COPY src src

RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -Dmaven.test.skip=true clean package

EXPOSE 8080

CMD ["java", "-jar", "target/pacopix-app-0.0.1-SNAPSHOT.jar"]
