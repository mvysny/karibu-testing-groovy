import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    groovy
    `java-library`
    `maven-publish`
    signing
    alias(libs.plugins.nexus.publish)
}

defaultTasks("clean", "build")

if (JavaVersion.current() < JavaVersion.VERSION_21) {
    throw GradleException("Karibu-Testing Groovy requires JDK 21; current JDK is ${JavaVersion.current()}")
}

group = "com.github.mvysny.kaributesting"
version = "1.0.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    api(libs.karibu.testing)
    api(libs.groovy)
    // IDEA language injections
    api(libs.jetbrains.annotations)

    // Don't compile-depend on vaadin-core: the app itself manages its Vaadin dependencies.
    compileOnly(libs.vaadin.core)
    testImplementation(libs.vaadin.core)

    implementation(libs.junit.jupiter.api)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(libs.slf4j.simple)

    // needs to be here otherwise Groovy compiler crashes
    testImplementation(libs.spring.data.commons)
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    withJavadocJar()
    withSourcesJar()
}

tasks.withType<Javadoc> {
    isFailOnError = false
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        // to see the exceptions of failed tests in CI console.
        exceptionFormat = TestExceptionFormat.FULL
        showCauses = true
    }
}

publishing {
    publications {
        create("mavenJava", MavenPublication::class.java).apply {
            artifactId = "karibu-testing-groovy"
            pom {
                description = "Groovy bindings for Karibu Testing, support for browserless Vaadin testing"
                name = "karibu-testing-groovy"
                url = "https://github.com/mvysny/karibu-testing-groovy"
                licenses {
                    license {
                        name = "The Apache Software License, Version 2.0"
                        url = "http://www.apache.org/licenses/LICENSE-2.0.txt"
                        distribution = "repo"
                    }
                }
                developers {
                    developer {
                        id = "mavi"
                        name = "Martin Vysny"
                        email = "martin@vysny.me"
                    }
                }
                scm {
                    url = "https://github.com/mvysny/karibu-testing-groovy"
                }
            }
            from(components["java"])
        }
    }
}

if (project.properties["signing.keyId"] != null) {
    signing {
        sign(publishing.publications["mavenJava"])
    }
}

nexusPublishing {
    repositories {
        // see https://central.sonatype.org/publish/publish-portal-ossrh-staging-api/#configuration
        sonatype {
            nexusUrl.set(uri("https://ossrh-staging-api.central.sonatype.com/service/local/"))
            snapshotRepositoryUrl.set(uri("https://central.sonatype.com/repository/maven-snapshots/"))
        }
    }
}
