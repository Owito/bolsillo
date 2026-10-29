# Bolsillo

Control de gastos personales sin conexión para Android e iOS, con Kotlin Multiplatform y Compose
Multiplatform. Proyecto del Grupo 7 en Énfasis en Programación Móvil (Politécnico Grancolombiano, 2026).
Esta guía es para quien llegue sin contexto: qué hay, cómo se corre y qué no se rompe.

## Antes de tocar nada

- La intención (lo que nunca debe pasar y lo que la app garantiza) está en
  `specs/001-registro-gastos/intencion.md`. Cada cambio se justifica contra una intención I-0X.
- Las decisiones con su porqué y lo descartado están en `specs/001-registro-gastos/descubrimiento.md`.
- El plan está en `docs/PLAN.md` y `docs/PLAN-PASO2-construir.md`; el diseño, en `docs/diseno/`
  (dirección vigente: Cuenta clara, `docs/diseno/cuenta-clara.md` y `docs/diseno/tokens/cuenta-clara.json`).

## Comandos

```bash
# Pruebas que corre el CI (con --rerun-tasks para conteos reales)
./gradlew :dominio:jvmTest :datos:jvmTest :ui:jvmTest --no-daemon --console=plain

# APK de depuración y escritorio
./gradlew :app:android:assembleDebug :app:escritorio:compileKotlinJvm --no-daemon --console=plain

# Escritorio (ventana del tamaño de un teléfono)
./gradlew :app:escritorio:run

# Android en el emulador
"$ANDROID_HOME/emulator/emulator" -avd Pixel_6_API_35 -no-snapshot-load &
adb install -r app/android/build/outputs/apk/debug/android-debug.apk
adb shell am start -n com.owito.bolsillo/com.owito.bolsillo.android.ActividadPrincipal
```

## Arquitectura

Dependencias en un solo sentido: `app/* -> ui -> dominio` y `app/* -> datos -> dominio`. Cada módulo
tiene su `AGENTS.md` con lo que vive ahí y sus invariantes.

| Módulo | Qué es |
|---|---|
| `dominio/` | Kotlin puro: dinero, movimientos, categorías, mes de Bogotá, balance; puertos |
| `datos/` | Room KMP: implementa los puertos del dominio |
| `ui/` | Compose compartido: tema de Cuenta clara y las cinco pantallas |
| `app/android/` | la app que se entrega (APK) |
| `app/escritorio/` | solo para desarrollar sin emulador; no se entrega |

Los targets de iOS se declaran solo cuando el host es macOS (`HostManager.hostIsMac`); el CI de macOS
los compila.

## Reglas

- Código, comentarios, pruebas y commits en español, con nombres de tipo en español.
- Commits en Conventional Commits (`feat(registro): ...`), sin trailers de atribución.
- Ninguna mención a herramientas de terceros que generen código, en ningún archivo versionado.
- Montos en pesos enteros (`Long`), nunca `Double`. Meses agrupados con la zona America/Bogota.
- La app no declara el permiso `INTERNET` (intención I-02).
- `main` solo recibe PR.
- El proyecto usa desarrollo guiado por specs (SDD): la constitución está en `specs/constitucion.md` y cada
  funcionalidad en `specs/NNN-<nombre>/` (`spec.md`, `plan.md`, `tasks.md`, `evals.md`); un cambio entra por el
  artefacto más alto que toca (intención, constitución, spec o plan) y de ahí baja a las tareas y al código.
