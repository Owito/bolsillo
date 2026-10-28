# datos

Implementa los puertos del dominio con Room KMP y SQLite empaquetado. Es dueño del esquema de la base.

## Invariantes

- I-01: lo guardado se lee igual después de cerrar y reabrir la base (prueba en `src/jvmTest`).
- El esquema se versiona y se exporta en `schemas/`; un cambio de esquema lleva su migración.

## Qué no se hace aquí

- No se exponen entidades de Room fuera del módulo: hacia afuera solo salen tipos del dominio.
- Los DAO son `suspend` (Room KMP lo exige fuera de Android); el `runBlocking` vive en el repositorio,
  no en el dominio.
