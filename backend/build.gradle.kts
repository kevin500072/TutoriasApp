import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// =====================================================
//  BACKEND: API REST con Ktor + MySQL (se despliega en Railway)
// =====================================================
plugins {
    kotlin("jvm") version "2.4.20"
    kotlin("plugin.serialization") version "2.4.20"
    application
}

group = "com.tutorias"
version = "1.0.0"

application {
    mainClass.set("com.tutorias.backend.ApplicationKt")
}

val ktorVersion = "3.1.1"
val exposedVersion = "0.59.0"

dependencies {
    // Servidor Ktor
    implementation("io.ktor:ktor-server-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-netty-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-cors-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-status-pages-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-call-logging-jvm:$ktorVersion")

    // Base de datos: Exposed (ORM de Kotlin) + driver de MySQL + pool de conexiones
    implementation("org.jetbrains.exposed:exposed-core:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-jdbc:$exposedVersion")
    implementation("com.mysql:mysql-connector-j:9.1.0")
    implementation("com.zaxxer:HikariCP:6.2.1")

    // Encriptar contraseñas
    implementation("org.mindrot:jbcrypt:0.4")

    // Logs
    implementation("ch.qos.logback:logback-classic:1.5.16")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Railway ejecuta: ./gradlew installDist  ->  build/install/tutorias-backend/bin/tutorias-backend
