# Build stage
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

# Copy các file cấu hình gradle trước để cache layer
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Cấp quyền thực thi cho file gradlew
RUN chmod +x ./gradlew

# Cache dependencies - layer này chỉ rebuild khi build.gradle thay đổi
RUN ./gradlew dependencies --no-daemon

# Copy code
COPY src src

# Build bằng gradlew thay vì gradle
RUN ./gradlew build -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]