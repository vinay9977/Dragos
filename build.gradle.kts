plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.ktor)
    alias(libs.plugins.shadow)
}

group = "com.dragos.test"
version = "0.0.1"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(24)
    }
}

application {
    mainClass = "io.ktor.server.netty.EngineMain"

    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(libs.koinBom))
    implementation(libs.jacksonJsr310)
    implementation(libs.kaml)
    implementation(libs.koinCore)
    implementation(libs.koinKtor)
    implementation(libs.koinSlf4j)
    implementation(libs.kotlinLogging)
    implementation(libs.ktorServerAuth)
    implementation(libs.ktorServerCallId)
    implementation(libs.ktorServerCallLogging)
    implementation(libs.ktorServerContentNegotiation)
    implementation(libs.ktorServerCore)
    implementation(libs.ktorServerForwardedHeader)
    implementation(libs.ktorServerNetty)
    implementation(libs.ktorServerSerializationJackson)
    implementation(libs.ktorServerStatusPages)
    runtimeOnly(libs.logback)
    testImplementation(libs.kotestAssertions)
    testImplementation(libs.kotestReporterHtml)
    testImplementation(libs.kotestReporterXml)
    testImplementation(libs.kotestRunner)
    testImplementation(libs.ktorClientContentNegotiation)
    testImplementation(libs.ktorServerTestHost)
}

tasks {
    withType<Test>().configureEach {
        useJUnitPlatform()
        jvmArgs("--add-opens=java.base/java.util=ALL-UNNAMED")
    }

    wrapper {
        gradleVersion = "9.3.0"
    }

    updateDaemonJvm {
        languageVersion = JavaLanguageVersion.of(24)
    }
}
