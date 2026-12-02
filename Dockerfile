FROM node:22-alpine AS portal
WORKDIR /app
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS api
WORKDIR /app
COPY backend/pom.xml ./
COPY backend/src/ ./src/
COPY --from=portal /app/dist/jaza/browser/ ./src/main/resources/static/
RUN mvn -q -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre-noble
RUN apt-get update && apt-get install -y --no-install-recommends postgresql-client-16 && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=api /app/target/jaza-api-*.jar app.jar
COPY deploy/render-start.sh /app/start.sh
COPY deploy/copy-postgres.sh deploy/migration-manifest.sql /app/
USER 10001
EXPOSE 10000
ENTRYPOINT ["/bin/sh", "/app/start.sh"]
