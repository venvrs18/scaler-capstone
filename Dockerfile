# syntax=docker/dockerfile:1

FROM eclipse-temurin:21-jdk AS builder
WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY common-lib/pom.xml common-lib/pom.xml
COPY user-service/pom.xml user-service/pom.xml
COPY product-service/pom.xml product-service/pom.xml
COPY cart-service/pom.xml cart-service/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY payment-service/pom.xml payment-service/pom.xml
COPY notification-service/pom.xml notification-service/pom.xml

RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY common-lib/src/ common-lib/src/
COPY user-service/src/ user-service/src/
COPY product-service/src/ product-service/src/
COPY cart-service/src/ cart-service/src/
COPY order-service/src/ order-service/src/
COPY payment-service/src/ payment-service/src/
COPY notification-service/src/ notification-service/src/

ARG SERVICE_MODULE=user-service
RUN ./mvnw -pl common-lib,${SERVICE_MODULE} -am clean package -DskipTests -B

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

ARG SERVICE_MODULE=user-service
ENV SERVICE_MODULE=${SERVICE_MODULE}

RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser
COPY --from=builder /workspace/${SERVICE_MODULE}/target/*.jar /app/app.jar
RUN chown -R appuser:appgroup /app

USER appuser
ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTS:-} -jar /app/app.jar"]