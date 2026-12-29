FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
EXPOSE 9009
COPY build/libs/*-0.0.1-SNAPSHOT.jar spring-boot-excel-auth-image.jar
ENTRYPOINT ["java", "-jar", "/app/spring-boot-excel-auth-image.jar"]