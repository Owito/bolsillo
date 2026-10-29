# datos

Implementa los puertos del dominio con Room KMP y SQLite empaquetado. Es dueño del esquema de la base.

## Invariantes

- I-01: lo guardado se lee igual después de cerrar y reabrir la base. Prueba: `PersistenciaTest`
  en `src/jvmTest` (base SQLite real en disco, diez movimientos de HU-008 y trescientos generados
  con semilla fija), que además comprueba que Room se comporta igual que el repositorio en memoria.
- El esquema se versiona y se exporta en `schemas/`; un cambio de esquema lleva su migración en
  `MIGRACIONES`, nunca una migración destructiva. Pruebas: `EsquemaTest` y `MigracionTest`.
- I-01 al instalar encima: una base en la versión 1 pasa a la 2 con exactamente los mismos
  movimientos (montos, categorías, tipos e instantes con nanosegundos). `MigracionTest` lo prueba con
  `MigrationTestHelper` (que además valida contra `schemas/.../2.json`) y con una base v1 armada con el
  SQL del esquema 1 exportado y abierta con `abrirBaseDeBolsillo`; una base de una versión que la app no
  conoce no se abre y no se borra.
- HU-006: la constancia de "ya avisé este mes" vive en la fila del tope, así que sobrevive a cerrar la
  app. Prueba: `PersistenciaTest.elAvisoDelMesNoSeRepiteDespuesDeCerrarYReabrir`.
- El instante se guarda en dos columnas (segundos y nanosegundos) y el tipo y la categoría como
  slugs estables: así la lectura devuelve exactamente lo que se guardó.
- HU-010 sin cambio de esquema: `actualizar` es un `UPDATE` por la clave primaria que nunca inserta (si
  no existe, es un error) y `deId` una consulta. Lo editado se lee igual al reabrir, con el mismo
  instante hasta el nanosegundo; lo borrado y deshecho vuelve idéntico. Prueba: `CorreccionesEnLaBaseTest`
  (SQLite real en disco, y el contrato contra el repositorio en memoria).

## Qué hay

- `BaseDeBolsillo` (Room, versión 2: `movimiento` y `tope`), con las entidades, los DAO y la migración
  `MIGRACION_1_A_2` `internal`.
- `RepositorioDeMovimientosRoom` y `RepositorioDeTopesRoom`, que implementan los puertos del dominio.
- `abrirBaseDeBolsillo(contexto)` en Android y `abrirBaseDeBolsillo(archivo)` en JVM.

## Qué no se hace aquí

- No se exponen entidades de Room fuera del módulo: hacia afuera solo salen tipos del dominio.
- Los DAO son `suspend` (Room KMP lo exige fuera de Android); el `runBlocking` vive en el repositorio,
  no en el dominio.
