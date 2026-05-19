# Multistage Dockerfile - sdílený pro všechny LibraFlow Spring Boot mikroslužby.
#
# Build argument MODULE určuje který submodul se buildí.
# Příklad: docker build --build-arg MODULE=libraflow-user-service -t libraflow/user-service .

# ===== Build stage =====
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /build

# Vrstva 1: jen POMy (cache layer pro deps - rebuild jen pokud se POMy změní)
COPY pom.xml ./
COPY libraflow-common/pom.xml libraflow-common/
COPY libraflow-api-gateway/pom.xml libraflow-api-gateway/
COPY libraflow-auth-server/pom.xml libraflow-auth-server/
COPY libraflow-user-service/pom.xml libraflow-user-service/
COPY libraflow-catalog-service/pom.xml libraflow-catalog-service/
COPY libraflow-order-service/pom.xml libraflow-order-service/
#COPY libraflow-notification-service/pom.xml libraflow-notification-service/

# Stáhneme všechny deps offline (cachovaná layer)
# Verzia po pridani notification service
#RUN mvn -B -pl libraflow-common,libraflow-api-gateway,libraflow-auth-server,libraflow-user-service,libraflow-catalog-service,libraflow-order-service,libraflow-notification-service dependency:go-offline
RUN mvn -B -pl libraflow-common,libraflow-api-gateway,libraflow-auth-server,libraflow-user-service,libraflow-catalog-service,libraflow-order-service dependency:go-offline

# Vrstva 2: source code
COPY libraflow-common libraflow-common/
COPY libraflow-api-gateway libraflow-api-gateway/
COPY libraflow-auth-server libraflow-auth-server/
COPY libraflow-user-service libraflow-user-service/
COPY libraflow-catalog-service libraflow-catalog-service/
COPY libraflow-order-service libraflow-order-service/
#COPY libraflow-notification-service libraflow-notification-service/

ARG MODULE
RUN mvn -B -pl ${MODULE} -am clean package -DskipTests

# ===== Runtime stage =====
FROM eclipse-temurin:21-jre-noble
WORKDIR /app

ARG MODULE
# spring-boot-maven-plugin generuje *.jar.original a *.jar (executable) - chceme executable
COPY --from=builder /build/${MODULE}/target/${MODULE}-*.jar app.jar

EXPOSE 8080 8081 8082 8083 8084 9000
ENV JAVA_OPTS="-XX:+UseG1GC -XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
