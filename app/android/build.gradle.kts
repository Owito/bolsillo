import com.android.build.api.artifact.SingleArtifact
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(project(":ui"))
            implementation(project(":datos"))
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(libs.androidx.activity.compose)
        }
    }
}

android {
    namespace = "com.owito.bolsillo.android"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.owito.bolsillo"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // 1.0.0 es la versión de la entrega final; el código sube para que instale encima de la 0.1.0 (D-63).
        versionCode = 2
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        // Sin firma propia todavía: debug usa la llave de depuración del SDK.
        release {
            isMinifyEnabled = false
        }
    }
}

/**
 * I-02: los datos no salen del teléfono. Lee el manifiesto final (el fusionado con el de cada
 * dependencia, que es el que va en el APK) y falla si declara el permiso INTERNET. Mirar solo el
 * manifiesto propio no basta: una librería puede traer el permiso por la fusión.
 */
abstract class VerificarSinPermisoDeInternet : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val manifiesto: RegularFileProperty

    @TaskAction
    fun verificar() {
        val archivo = manifiesto.get().asFile
        val fabrica = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val documento = fabrica.newDocumentBuilder().parse(archivo)
        val espacioAndroid = "http://schemas.android.com/apk/res/android"
        val declarados = listOf("uses-permission", "uses-permission-sdk-23").flatMap { etiqueta ->
            val nodos = documento.getElementsByTagName(etiqueta)
            (0 until nodos.length).map { (nodos.item(it) as Element).getAttributeNS(espacioAndroid, "name") }
        }
        val prohibidos = declarados.filter { it == "android.permission.INTERNET" }
        if (prohibidos.isNotEmpty()) {
            throw GradleException(
                "I-02: el manifiesto final declara android.permission.INTERNET ($archivo). " +
                    "Bolsillo no usa la red: quita el permiso o la dependencia que lo trae.",
            )
        }
        logger.lifecycle("I-02: el manifiesto final no declara INTERNET (permisos: ${declarados.ifEmpty { listOf("ninguno") }.joinToString()})")
    }
}

// La verificación corre con cada assemble de su variante (assembleDebug en el CI) y con check.
androidComponents {
    onVariants { variante ->
        val sufijo = variante.name.replaceFirstChar { it.uppercase() }
        val verificar = tasks.register<VerificarSinPermisoDeInternet>("verificarSinInternet$sufijo") {
            group = "verification"
            description = "Falla si el manifiesto final de $sufijo declara el permiso INTERNET (I-02)."
            manifiesto.set(variante.artifacts.get(SingleArtifact.MERGED_MANIFEST))
        }
        tasks.matching { it.name == "assemble$sufijo" || it.name == "check" }.configureEach { dependsOn(verificar) }
    }
}
