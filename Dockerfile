FROM node:20-alpine AS frontend
WORKDIR /frontend
COPY mrs-admin/package.json mrs-admin/package-lock.json ./
RUN npm ci
COPY mrs-admin ./
RUN npm run build

FROM eclipse-temurin:17-jdk-alpine AS backend
WORKDIR /app
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:resolve
COPY src src
COPY --from=frontend /frontend/dist src/main/resources/static/
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=backend /app/target/*.jar app.jar
EXPOSE 8080
ENV TZ=Asia/Shanghai
ENTRYPOINT ["java", "-jar", "app.jar"]
