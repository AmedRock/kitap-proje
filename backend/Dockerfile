# Render bu dosyayla backend'i derleyip çalıştırır.

# 1. aşama: Maven ile projeyi derle ve .jar dosyasını üret
FROM maven:3.9-eclipse-temurin-17 AS derleme
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# 2. aşama: sadece Java çalışma ortamı ile .jar dosyasını çalıştır
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=derleme /app/target/kitap-takas.jar app.jar
EXPOSE 8080
# Render ücretsiz planda 512 MB bellek var, Java'nın bunun %75'ini kullanmasına izin veriyoruz
# Render'ın saati UTC; kayıt tarihleri Türkiye saatiyle yazılsın diye saat dilimi veriliyor
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-Duser.timezone=Europe/Istanbul", "-jar", "app.jar"]
