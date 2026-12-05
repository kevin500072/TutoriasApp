# ---------- Etapa 1: compilar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x ./gradlew && ./gradlew installDist --no-daemon

# ---------- Etapa 2: ejecutar ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/install/tutorias-backend/ ./
# Railway define la variable PORT automáticamente
EXPOSE 8080
CMD ["./bin/tutorias-backend"]
