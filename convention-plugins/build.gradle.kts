plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
}

// The Gradle daemon may run on a newer JDK (e.g. 21) than Kotlin 1.9 understands.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = "17"
}
