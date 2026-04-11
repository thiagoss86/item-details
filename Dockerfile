FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

# Copia tudo
COPY . .

# Dá permissão para o Maven wrapper
RUN chmod +x mvnw

# Build da aplicação
RUN ./mvnw clean package -DskipTests

# Porta da aplicação
EXPOSE 8080

# Executa o jar
CMD ["java", "-jar", "target/item-details-0.0.1-SNAPSHOT.jar"]