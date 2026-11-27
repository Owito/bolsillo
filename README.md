# Bolsillo

Control de gastos personales para Android e iOS que funciona completo sin internet: se registra cada
ingreso o gasto en pocos pasos, se asigna a una categoría y se ve el balance del mes con un gráfico.
Todo se guarda en el teléfono, sin cuentas en un servidor.

Proyecto académico del Grupo 7 en Énfasis en Programación Móvil, Politécnico Grancolombiano (2026).
Kotlin Multiplatform y Compose Multiplatform.

## Estado

Versión 1.0.0, la de la entrega final del curso. Los 21 requerimientos funcionales, en cinco módulos (Usuario,
Movimientos, Consulta del mes, Categorías y topes, y Resumen), están implementados y tienen pruebas
automáticas: 222 pruebas, 100 del dominio, 27 de datos y 95 de interfaz. La app de Android no declara el
permiso de internet; la compilación falla si alguna dependencia lo agrega.

## Instalar el APK

Android 8.0 o superior. En el teléfono, permitir la instalación de aplicaciones de fuentes desconocidas y abrir
el archivo `.apk`. Es una versión de depuración, firmada con la llave de depuración del SDK de Android; se
instala encima de la versión 0.1.0 sin perder los datos.

## Compilar y correr las pruebas

Requisitos: JDK 17 y el SDK de Android, con la variable `ANDROID_HOME` apuntando a él. La primera vez, Gradle
descarga sus dependencias, así que el computador necesita internet (el teléfono no).

```bash
# Windows (cmd o PowerShell, dentro de la carpeta del proyecto)
.\gradlew.bat :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain
.\gradlew.bat :app:android:assembleDebug --no-daemon --console=plain

# macOS o Linux
./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --rerun-tasks --no-daemon --console=plain
./gradlew :app:android:assembleDebug --no-daemon --console=plain
```

- Resultado de cada clase de prueba: `dominio/build/test-results/jvmTest/*.xml`, y lo mismo en `datos/` y `ui/`.
- Informe para leer en el navegador: `<módulo>/build/reports/tests/jvmTest/index.html`.
- APK: `app/android/build/outputs/apk/debug/android-debug.apk`.
- La compilación del APK imprime la verificación de permisos: `I-02: el manifiesto final no declara INTERNET`.

## Dónde está cada cosa

- Qué garantiza la app y qué nunca debe pasar: [`specs/001-registro-gastos/intencion.md`](specs/001-registro-gastos/intencion.md).
- Decisiones con su porqué: [`specs/001-registro-gastos/descubrimiento.md`](specs/001-registro-gastos/descubrimiento.md).
- Diseño (dirección Cuenta clara, tokens, mockups e ícono): [`docs/diseno/`](docs/diseno/).
- Guía de los módulos y comandos: [`AGENTS.md`](AGENTS.md).
