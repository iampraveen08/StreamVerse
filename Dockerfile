FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /workspace
COPY pom.xml ./
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN apt-get update && apt-get install -y netcat-openbsd default-mysql-client && rm -rf /var/lib/apt/lists/*
COPY --from=builder /workspace/target/streamverse-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "until mysqladmin ping -h mysql -u${MYSQL_USER:-root} -p${MYSQL_PASSWORD:-password} --silent; do echo waiting for mysql; sleep 2; done; until nc -z mongo 27017 && nc -z redis 6379 && nc -z kafka 9092; do echo waiting for services; sleep 2; done; exec java -jar app.jar"]
