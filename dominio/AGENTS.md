# dominio

Kotlin puro, 100 % `commonMain`: dinero, movimientos, categorías, el mes de Bogotá y el balance, más
los puertos que implementa `datos`.

## Invariantes (cada una anclada a una prueba en `src/commonTest`)

- I-03: un monto es un `Long` de pesos mayor que cero; el balance del mes es la suma exacta de
  ingresos menos la de gastos; la suma por categoría es el total de gastos y los porcentajes suman
  exactamente 100,0. Pruebas: `DineroTest`, `BalanceDelMesTest` y `PropiedadesDelDineroTest`
  (datos generados con semilla fija).
- I-06: el mes de un movimiento se calcula en America/Bogota, no en UTC ni en la zona del teléfono.
  Prueba: `MesDeBogotaTest` (bordes de medianoche y fin de mes).
- RF-05 y RF-08: los movimientos por día y el gasto acumulado del mes usan el día de Bogotá; cada
  movimiento queda en un solo día, las sumas de los días cuadran con las del mes y el último punto
  del acumulado es el total de gastos del mes. Prueba: `PorDiaTest` (bordes y propiedades).
- I-04 y RF-07 (HU-006): registrar guarda el movimiento antes de mirar ningún tope, así que superarlo
  nunca impide registrar; un gasto que deja su categoría por encima del tope avisa una sola vez por
  tope y por mes (subirlo, quitarlo o deshacer el gasto que avisó reinicia la regla). El estado del
  tope suma exacto los gastos de su categoría en el mes de Bogotá. Pruebas: `TopesTest` (un caso por
  escenario de HU-006) y `PropiedadesDeLosTopesTest` (secuencias al azar contra la regla escrita aparte).
- HU-010 (I-01, I-03, D-53): editar cambia monto, tipo y categoría y conserva el identificador y el
  instante (el movimiento sigue en su día y su mes de Bogotá); borrar no pide confirmación; deshacer una
  edición o un borrado devuelve el movimiento idéntico y las constancias de aviso como estaban. Cada
  corrección mueve el saldo de su mes exactamente lo que cambió el movimiento. Una corrección que deja una
  categoría en su tope o por debajo reinicia el aviso de ese mes; editar avisa como registrar, solo en el
  mes actual; borrar nunca avisa. Pruebas: `CorregirMovimientoTest` (un caso por escenario de HU-010),
  `TopesAlCorregirTest` y `PropiedadesDeLasCorreccionesTest` (editar y volver, borrar y deshacer, y la
  regla del aviso contra un modelo escrito aparte).

## Qué hay

- `Dinero`, `Movimiento`, `Categoria` (seis, con slug estable), `TipoDeMovimiento`.
- `Mes` (con `dias()`) y `ZONA_BOGOTA`; `BalanceDelMes`, `totalesPorCategoria`, `ResumenDelMes`.
- `agruparPorDia` y `MovimientosDelDia` (lo que entró y lo que salió cada día, sin neto, D-35) y
  `GastoAcumulado` (la serie del gasto del mes día por día, hasta hoy en el mes actual).
- `Tope`, `EstadoDelTope` (gastado, restante o exceso y porcentaje), `estadosDeTopes`, `AvisoDado`
  (la constancia de que ya se avisó: mes y gasto) y `Registro` (el movimiento y, si toca, el aviso).
- Casos de uso `RegistrarMovimiento` (devuelve el `Registro`), `ConsultarMes`, `FijarTope` y
  `CorregirMovimiento` (editar y borrar; devuelve la `Edicion` o el `Borrado` que permite deshacer). La
  regla del aviso del tope vive una sola vez en `AvisosDeTope` (interna) para registrar y corregir.
- Puertos `RepositorioDeMovimientos` (con `actualizar` y `deId`), `RepositorioDeTopes`, `Reloj` y
  `GeneradorDeIds`, más repositorios en memoria para pruebas.

## Qué no se hace aquí

- No se importa Room, Compose, corrutinas ni nada de una plataforma: el módulo no los declara.
- Los puertos son síncronos a propósito; quien llama elige dónde corre.
