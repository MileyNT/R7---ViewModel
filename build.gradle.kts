// Plugins por buildscript (no por el portal): plugins.gradle.org redirige
// el marker de AGP a Maven Central y ahi no existe (404). Google Maven y
// Central si sirven los artefactos.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.2.2")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.24")
    }
}

// Los modulos aplican los plugins sin version (resuelven desde el
// classpath del buildscript de arriba).
