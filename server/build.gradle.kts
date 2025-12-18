import org.gradle.api.JavaVersion

plugins {
    java
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "org.example"
version = "0.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

val jakartaVersion = "3.1.0"
val weldVersion = "5.0.0.Final"
val hibernateVersion = "6.3.0.Final"
val ehcacheVersion = "3.10.8"
val jakartaDataVersion = "1.0.1"
val resteasyVersion = "6.2.5.Final"

dependencies {
    // Jakarta APIs
    implementation("jakarta.persistence:jakarta.persistence-api:3.1.0")
    implementation("jakarta.validation:jakarta.validation-api:3.0.2")
    implementation("jakarta.ws.rs:jakarta.ws.rs-api:3.1.0")
    implementation("jakarta.enterprise:jakarta.enterprise.cdi-api:4.0.1")
    implementation("jakarta.inject:jakarta.inject-api:2.0.1")
    implementation("jakarta.transaction:jakarta.transaction-api:2.0.1")
    implementation("jakarta.data:jakarta.data-api:${jakartaDataVersion}")

    implementation("io.github.cdimascio:dotenv-java:3.0.0")
    implementation("org.jboss.resteasy:resteasy-multipart-provider:${resteasyVersion}")
    // Multipart provider needs Commons libs in some setups
    implementation("commons-io:commons-io:2.15.1")
    implementation("commons-fileupload:commons-fileupload:1.5")
    implementation("com.fasterxml.jackson.core:jackson-core:2.16.1")
    implementation("com.fasterxml.jackson.core:jackson-annotations:2.16.1")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.16.1")
    implementation("io.minio:minio:8.5.10")
    implementation("org.ehcache:ehcache:${ehcacheVersion}")
    implementation("org.hibernate.orm:hibernate-jcache:${hibernateVersion}")
    implementation("org.hibernate.orm:hibernate-core:${hibernateVersion}")
    // Bean Validation provider (required for Validator to work in standalone)
    implementation("org.hibernate.validator:hibernate-validator:8.0.1.Final")
    // EL implementation for message interpolation in validation
    implementation("org.glassfish.expressly:expressly:5.0.0")
    // JAXB for Ehcache XML config on Java 11+
    implementation("javax.xml.bind:jaxb-api:2.3.1")
    implementation("org.glassfish.jaxb:jaxb-runtime:2.3.3")
    implementation("com.sun.activation:javax.activation:1.2.0")
    // PostgreSQL JDBC driver for standalone runtime
    implementation("org.postgresql:postgresql:42.7.3")
    implementation("com.alibaba:druid:1.2.20")
    implementation("org.jboss.resteasy:resteasy-undertow:${resteasyVersion}")
    implementation("org.jboss.resteasy:resteasy-cdi:${resteasyVersion}")
    // JSON provider so RESTEasy can serialize/deserialize application/json
    implementation("org.jboss.resteasy:resteasy-jackson2-provider:${resteasyVersion}")
    implementation("org.jboss.weld.servlet:weld-servlet-core:5.1.6.Final")
    // Simple logger to print stacktraces in standalone
    implementation("org.slf4j:slf4j-simple:2.0.12")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
}

tasks.test {
    useJUnitPlatform()
}

// Если init.sql нужен на classpath, можно положить его в src/main/resources/db

// Remove WAR packaging and WildFly-specific tasks

application {
    mainClass.set("org.example.standalone.StandaloneServer")
}

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    archiveBaseName.set("server-standalone")
    archiveClassifier.set("")
    archiveVersion.set("")
    mergeServiceFiles()
}
