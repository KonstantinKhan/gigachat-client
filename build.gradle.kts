plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.kotlin.serialization)

    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.client.serialization.json)
    implementation(libs.ktor.client.logging)

    implementation(libs.logback.classic)

    implementation(libs.mcp)

    testImplementation(libs.kotest.framework.engine)
    testImplementation(libs.kotest.assertion.core)
}

application {
    mainClass = "com.khan366kos.template.gigachat.client.GigaChatClientMainKt"
}

tasks.test {
    useJUnitPlatform()
}
