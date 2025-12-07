import org.gradle.api.JavaVersion

plugins {
    java
    application
    war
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

dependencies {
    implementation("org.jboss.weld.se:weld-se-core:$weldVersion")
    implementation("jakarta.persistence:jakarta.persistence-api:3.1.0")
    implementation("jakarta.validation:jakarta.validation-api:3.0.2")
    implementation("jakarta.ws.rs:jakarta.ws.rs-api:3.1.0")
    providedCompile("org.glassfish.jersey.containers:jersey-container-servlet:3.1.0")
    providedCompile("org.glassfish.jersey.inject:jersey-hk2:3.1.0")
    providedCompile("org.glassfish.jersey.core:jersey-server:3.1.0")
    providedCompile("org.glassfish.jersey.containers:jersey-container-grizzly2-http:3.1.0")
    providedCompile("org.glassfish.jersey.media:jersey-media-sse:3.1.0")
    providedCompile("org.glassfish.jersey.media:jersey-media-json-jackson:3.1.0")
    // Use RESTEasy multipart in WildFly; provided by container at runtime
    providedCompile("org.jboss.resteasy:resteasy-multipart-provider:6.2.5.Final")
    implementation("org.hibernate.orm:hibernate-core:$hibernateVersion")
    implementation("org.hibernate.validator:hibernate-validator:8.0.1.Final")
    implementation("org.glassfish:jakarta.el:4.0.2")
    implementation("com.h2database:h2:2.2.224")
    implementation("org.postgresql:postgresql:42.6.0")
    // auth removed per requirements cleanup

    // logging
    implementation("org.jboss.logging:jboss-logging:3.5.1.Final")
    implementation("org.slf4j:slf4j-simple:2.0.9")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
}

application {
    mainClass.set("org.example.App")
}

tasks.test {
    useJUnitPlatform()
}

// Make SQL init script available on classpath at /db/init.sql
sourceSets {
    named("main") {
        resources {
            srcDir("db")
        }
    }
}

// Configure WAR packaging so we can produce server.war
tasks.war {
    archiveBaseName.set("server")
    // By default Gradle WAR includes main outputs and runtimeClasspath deps under WEB-INF/lib
    // Keep embedded libs to make it self-contained. For WildFly, you may later mark
    // container-provided deps (JAX-RS, CDI) as providedCompile/providedRuntime to avoid conflicts.
}
