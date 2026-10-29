# datos

Implementa los puertos del dominio con Room KMP y SQLite empaquetado. Es dueño del esquema de la base.

## Invariantes

- I-01: lo guardado se lee igual después de cerrar y reabrir la base. Prueba: `PersistenciaTest`
  en `src/jvmTest` (base SQLite real en disco, diez movimientos de HU-008 y trescientos generados
  con semilla fija), que además comprueba que Room se comporta igual que el repositorio en memoria.
- El esquema se versiona y se exporta en `schemas/`; un cambio de esquema lleva su migración.
  Prueba: `EsquemaTest`.
- El instante se guarda en dos columnas (segundos y nanosegundos) y el tipo y la categoría como
  slugs estables: así la lectura devuelve exactamente lo que se guardó.

## Qué hay

- `BaseDeBolsillo` (Room, versión 1), con la entidad y el DAO `internal`.
- `RepositorioDeMovimientosRoom`, que implementa el puerto del dominio.
- `abrirBaseDeBolsillo(contexto)` en Android y `abrirBaseDeBolsillo(archivo)` en JVM.

## Qué no se hace aquí

- No se exponen entidades de Room fuera del módulo: hacia afuera solo salen tipos del dominio.
- Los DAO son `suspend` (Room KMP lo exige fuera de Android); el `runBlocking` vive en el repositorio,
  no en el dominio.
