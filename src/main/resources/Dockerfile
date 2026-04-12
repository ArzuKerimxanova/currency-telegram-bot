FROM eclipse-temurin:21-jdk-jammy

# Jar faylını kopyalayırıq
COPY target/currency-telegrambot-1.0-SNAPSHOT.jar app.jar

# Tətbiqi işə salırıq
ENTRYPOINT ["java", "-jar", "/app.jar"]