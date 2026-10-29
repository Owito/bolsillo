# app

Las aplicaciones que cablean `ui` con `datos`: `android/` (la que se entrega como APK) y `escritorio/`
(solo para desarrollar sin emulador).

## Invariantes

- I-02: el manifiesto de Android no declara el permiso `INTERNET`. Lo verifica la tarea
  `verificarSinInternet<Variante>` de `android/build.gradle.kts` sobre el manifiesto final
  fusionado; corre con cada `assemble<Variante>` (así el CI la ejecuta con `assembleDebug`) y con
  `check`, y falla si el permiso aparece.

## Qué hay

- `android/`: `AplicacionBolsillo` abre la base una vez por proceso y arma `DependenciasDeBolsillo` con
  los movimientos y los topes sobre esa misma base;
  `ActividadPrincipal` muestra `AppBolsillo` y conecta el Atrás del sistema con la navegación.
- `escritorio/`: la misma interfaz con la base en `~/.bolsillo/bolsillo.db`.

## Qué no se hace aquí

- No va lógica de negocio: solo la construcción de dependencias (inyección manual) y la ventana o
  actividad que muestra `AppBolsillo`.
