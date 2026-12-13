# ==========================================
# Stage 2: Runtime
# ==========================================
FROM eclipse-temurin:21-jre-alpine

RUN apk upgrade --no-cache

WORKDIR /application

ENV JDK_JAVA_OPTIONS="-XX:MaxRAMPercentage=50.0 -Xss512k"

COPY --from=builder /app/build/libs/extracted/dependencies/ ./
COPY --from=builder /app/build/libs/extracted/spring-boot-loader/ ./
COPY --from=builder /app/build/libs/extracted/snapshot-dependencies/ ./
COPY --from=builder /app/build/libs/extracted/application/ ./

ENTRYPOINT ["java", "-jar", "application.jar"]