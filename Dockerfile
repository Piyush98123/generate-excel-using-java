FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
EXPOSE 9009
ADD target/spring-boot-excel-auth-image.jar spring-boot-excel-auth-image.jar
ENTRYPOINT ["java", "-jar", "/app/spring-boot-excel-auth-image.jar"]
