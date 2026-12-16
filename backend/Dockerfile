# Estágio de build: tem o JDK e o Maven. Nada daqui, além do jar, vai para a imagem final.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
# Os testes ficam no CI: eles usam Testcontainers, que precisa de um Docker dentro do build.
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -q package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /app/target/*.jar app.jar
COPY entrypoint.sh .
USER app
EXPOSE 8080
ENTRYPOINT ["sh", "entrypoint.sh"]
