import org.gradle.kotlin.dsl.annotationProcessor
import org.gradle.kotlin.dsl.withType

plugins {
    id("java")
    id("io.spring.dependency-management") version "1.1.7"
    id("org.springframework.boot") version "4.2.1"
    id("io.freefair.lombok") version "9.2.0"
    jacoco
}

group = "org.bazar"
version = "1.0.10"
description = "bazar-chat"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencyLocking {
    lockAllConfigurations()
}

jacoco {
    toolVersion = "0.8.10"
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)
    }
}

tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                minimum = 0.8.toBigDecimal()
            }
        }
    }
}

repositories {
    mavenCentral()
    mavenLocal()

    maven {
        url = uri("https://maven.pkg.github.com/Xatas-dev/bazar-authorization-sdk")
        credentials {
            password = System.getenv("GITHUB_TOKEN")
                ?: project.findProperty("gpr.token") as String?
            username = System.getenv("GITHUB_ACTOR")
                ?: project.findProperty("gpr.user") as String?
        }
    }
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:4.2.1") {
            // Namastack Outbox собран с Kotlin 2.5, а BOM Spring Boot 4.2 понижает kotlin-stdlib
            bomProperty("kotlin.version", "2.5.0")
        }
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:2026.0.1")
    }
}

dependencies {
    // Web
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-websocket")

    implementation("io.swagger.core.v3:swagger-annotations:2.2.38")
    implementation("io.swagger.core.v3:swagger-models:2.2.38")

    // Observability
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // Database
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    runtimeOnly("org.postgresql:postgresql:42.7.12")

    // Security
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.bazar:bazar-authorization-sdk:1.0.1")

    // Kafka
    implementation("org.springframework.boot:spring-boot-starter-kafka")

    // Transactional outbox
    implementation("io.namastack:namastack-outbox-starter-jdbc:2.1.0")
    implementation("io.namastack:namastack-outbox-kafka:2.1.0")

    //Feign
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign")

    // Cache
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("com.github.ben-manes.caffeine:caffeine")

    // Web Push
    implementation("nl.martijndwars:web-push:5.1.2")
    implementation("org.apache.httpcomponents:httpasyncclient:4.1.5")
    implementation("org.bitbucket.b_c:jose4j:0.9.6")
    implementation("org.bouncycastle:bcprov-jdk18on:1.85.2")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.85")

    // AOP
    implementation("org.springframework.boot:spring-boot-starter-aspectj")

    // Jackson 2 compatibility
    implementation("org.springframework.boot:spring-boot-jackson2")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

    // Other
    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

    implementation("net.javacrumbs.shedlock:shedlock-spring:5.13.0")
    implementation("net.javacrumbs.shedlock:shedlock-provider-jdbc-template:5.13.0")

    // Test
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-websocket-test")
    testImplementation("org.springframework.security:spring-security-test")

    // Testcontainers 2.x
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")

    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testImplementation("org.springframework.kafka:spring-kafka-test")
    testImplementation("org.awaitility:awaitility:4.3.0")
    testImplementation("org.wiremock:wiremock-standalone:3.10.0")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.2.1")

    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Constraints for vulnerable transitive dependencies
    constraints {
        implementation("org.asynchttpclient:async-http-client:3.0.14") {
            because("Fixes vulnerabilities in the version pulled by web-push")
        }

        implementation("org.bitbucket.b_c:jose4j:0.9.6") {
            because("Fixes vulnerabilities in the version pulled by web-push")
        }

        implementation("at.yawk.lz4:lz4-java:1.11.4") {
            because("Fixes vulnerabilities in LZ4")
        }

        implementation("com.google.guava:guava:33.7.2-android") {
            because("Fixes the reported Guava vulnerability")
        }

        implementation("com.google.protobuf:protobuf-java:3.25.5") {
            because("Fixes the reported Protobuf vulnerability")
        }

        implementation("commons-fileupload:commons-fileupload:1.6.0") {
            because("Fixes the reported Commons FileUpload vulnerability")
        }

        implementation("io.grpc:grpc-netty-shaded:1.75.0") {
            because("Fixes the reported gRPC Netty vulnerability")
        }

        implementation("org.xerial.snappy:snappy-java:1.1.10.9") {
            because("Fixes the reported Snappy vulnerability")
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.compilerArgs.add("-Amapstruct.defaultComponentModel=spring")
}
