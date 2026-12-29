FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
# Dependencies first, so a code change does not download them again.
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle gradle
RUN ./gradlew dependencies --configuration runtimeClasspath --no-daemon -q > /dev/null
COPY src src
RUN ./gradlew bootJar --no-daemon -q && java -Djarmode=tools -jar build/libs/*.jar extract --destination extracted

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/extracted/lib lib
COPY --from=build /app/extracted/*.jar app.jar
# Tuned for a 512 MB instance with a fraction of a CPU: small heap, cheapest GC, fastest JIT.
ENV JAVA_TOOL_OPTIONS="-Xmx200m -Xss512k -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:ReservedCodeCacheSize=48m"
# Starts the app once without a database and archives the loaded classes, which makes real starts much faster.
RUN java -XX:ArchiveClassesAtExit=app.jsa -Dspring.context.exit=onRefresh \
    -Dspring.flyway.enabled=false -Dspring.jpa.hibernate.ddl-auto=none \
    -Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect \
    -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
    -jar app.jar
USER nobody
CMD ["java", "-XX:SharedArchiveFile=app.jsa", "-jar", "app.jar"]
