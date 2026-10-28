# app

Las aplicaciones que cablean `ui` con `datos`: `android/` (la que se entrega como APK) y `escritorio/`
(solo para desarrollar sin emulador).

## Invariantes

- I-02: el manifiesto de Android no declara el permiso `INTERNET` (prueba en el CI).

## Qué no se hace aquí

- No va lógica de negocio: solo la construcción de dependencias (inyección manual) y la ventana o
  actividad que muestra `AppBolsillo`.
