import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.konan.target.HostManager

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
}

kotlin {
    jvm()
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    // Los targets de Apple solo se declaran en macOS: fuera de ahí no compilan y su sola
    // declaración obliga a bajar la distribución de Kotlin/Native. El CI de macOS los compila.
    if (HostManager.hostIsMac) {
        iosArm64()
        iosSimulatorArm64()
    }

    sourceSets {
        // kotlin.time.Instant y kotlin.uuid siguen marcados como experimentales en esta versión.
        all {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
            languageSettings.optIn("kotlin.uuid.ExperimentalUuidApi")
        }
        // Frontera como mecanismo: el dominio no declara Room, Compose ni corrutinas.
        // Si alguien los importa aquí, no compila.
        commonMain.dependencies {
            // api: Mes y enBogota() exponen tipos de kotlinx-datetime.
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.owito.bolsillo.dominio"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
