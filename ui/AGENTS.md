# ui

Compose Multiplatform compartido: el tema de la dirección Cuenta clara
(`docs/diseno/tokens/cuenta-clara.json`, fuente única) y las cinco pantallas (Inicio, Registro,
Historial, Categorías, Resumen).

## Invariantes

- I-05: un gasto se registra en máximo tres interacciones desde Inicio: tocar Registrar, escribir el
  monto y tocar la categoría, que guarda (D-06). Prueba: `RegistroEnTresPasosTest`. Los escenarios
  de HU-001, HU-003 y HU-009 en pantalla están en `PantallasTest`.
- Ningún contenido queda tapado por Registrar ni por la barra de navegación: van en una zona fija
  inferior (`MarcoDePantalla`, un `Scaffold` con el muelle como barra inferior) y el contenido se
  desplaza por encima. Registrar tiene la forma del botón flotante extendido, pero anclado en el
  muelle: la lista termina encima. Pruebas: `MarcoTest` y `PantallasTest`.
- I-09: todo texto llega a 4,5:1 y todo elemento gráfico necesario a 3:1 (WCAG 2.1 AA), en claro y en
  oscuro, calculado desde el tema. Prueba: `ContrasteTest`. El tema es igual a `cuenta-clara.json`
  (colores, roles de Material 3 y propios, tipografía, medidas y movimiento). Prueba: `TokensTest`.
- I-09: cada categoría va con icono, nombre y color, nunca solo con color. Prueba:
  `CategoriaEnLaFilaTest`. Ingreso y gasto se distinguen con signo y palabra, no solo con color.
- HU-004 (I-06): Inicio, Historial, Resumen y Categorías miran un solo mes, el de `EstadoDeBolsillo`;
  las flechas no pasan del mes actual de Bogotá, el mes se conserva al cambiar de sección y vuelve al
  actual al abrir la app o al registrar. Cada día del Historial dice lo que entró y lo que salió, sin
  neto (D-35). Pruebas: `HistorialPorMesTest` (un caso por escenario) y `LogicaDeInterfazTest`.
- HU-007 (I-03): los porcentajes que se ven suman 100,0; cada barra lleva nombre, monto y porcentaje
  en texto; el gasto día a día tiene su texto para el lector de pantalla; un mes sin gastos muestra un
  mensaje y no un gráfico vacío. Las barras crecen una sola vez al entrar (token `grafico`) y con la
  escala de animación en cero aparecen completas. Prueba: `GraficoDelMesTest`.
- HU-006 (I-04, RF-07): Categorías muestra cada tope como el mockup (con tope, "Llevas $ X de $ Y",
  porcentaje y barra hacia el tope; pasado, barra en `alerta` con la marca del tope y "$ N por encima del
  tope" en el contenedor de alerta; sin tope, "Sin tope · $ X este mes" y "Fijar tope"). La hoja del tope
  usa el teclado propio y exige un monto mayor que cero. Un gasto que pasa el tope se guarda igual y la
  confirmación con Deshacer lleva el aviso, una sola vez por tope y por mes; ningún diálogo bloquea. Los
  textos de los topes viven en `TextosDeTope` y nunca dicen "te pasaste", "fallaste", "cuidado" ni "mal".
  Pruebas: `TopesEnPantallaTest` (un caso por escenario de HU-006, la hoja, el aviso único, la barra en
  naranja con su marca y el lenguaje) y los pares nuevos de `ContrasteTest`.
- D-41 y D-42: al recrear la actividad (cambio del tamaño de letra) ninguna pantalla abre desplazada: el
  desplazamiento del marco vive en memoria, como la navegación. Prueba: `RecrearLaActividadTest`.
- HU-010 (RF-09, D-53 a D-58): tocar una fila de movimiento (en Historial o en Inicio, la misma pieza)
  abre la hoja de detalle, una hoja modal como la del tope, con "Editar" y, al final y separado por 24 dp
  o más, "Borrar" con contorno en `fallo`. Editar abre Registro en modo edición ("Editar gasto", tipo y
  monto cargados, el monto seleccionado, la fecha que no cambia y la categoría actual marcada); tocar una
  categoría guarda, como al registrar (D-06), y vuelve a la pantalla de origen. Borrar no pide
  confirmación. Las dos dejan en el muelle de esa pantalla la confirmación con Deshacer, que devuelve el
  movimiento idéntico. Los textos viven en `TextosDeMovimiento`. Pruebas: `EditarYBorrarTest` (un caso por
  escenario de HU-010, Inicio, cerrar sin guardar, el aviso del tope, objetivos de 48 dp y letra al 130 %
  a 360 dp sin recortes) y los pares nuevos de `ContrasteTest`.

- HU-011 (RF-USU-01, D-62): sin perfil, la app muestra Bienvenida antes de todo; pide un nombre o alias de 1 a 30
  caracteres, no deja pasar de 30, un nombre en blanco no se guarda y lo dice en `fallo`; con perfil abre en
  Inicio, que saluda "Hola, <nombre>". Empezar mide 48 dp o más y va sobre la barra de gestos y el teclado. Los textos
  viven en `TextosDePerfil` y dicen que no es una cuenta ni sale a internet. Pruebas: `BienvenidaTest`.

## Qué hay

- `tema/`: `ColoresDeBolsillo` (claro y oscuro, con los doce colores de categoría),
  `TipografiaDeBolsillo` (Manrope en `.ttf` estáticos 500, 600, 700 y 800 de google/fonts, SIL OFL
  1.1, licencia en `src/commonMain/composeResources/files/licencias`), `Medidas`, `Formas`, `Sombra`,
  `Movimiento` y `TemaDeBolsillo`.
- `AppBolsillo` (raíz), `Navegacion` (pila propia, sin librería), `EstadoDeBolsillo` y
  `DependenciasDeBolsillo` (lo que las apps inyectan: movimientos, topes, reloj e identificadores),
  `Confirmacion` (lo que se puede deshacer y en qué pantalla se muestra), `MontoEnEdicion` (con el monto
  cargado como seleccionado), `Formato`, `TextosDeTope` y `TextosDeMovimiento`.
- `pantallas/`: Bienvenida (registro del primer uso), Inicio (con su estado vacío), Registro (también en modo edición), Historial, Categorías
  (con la hoja del tope, una hoja modal de Material 3), Resumen y `HojaDelMovimiento`.
- `componentes/`: iconos propios (de `docs/diseno/mockups/cuenta-clara/iconos.svg`, prueba
  `IconosTest`), `MarcoDePantalla`, `BotonRegistrar`, `BarraDeNavegacion` y las piezas: tarjeta del
  mes, selector de mes (`SelectorDeMes` con `MesDePantalla`), chip de categoría, fila de movimiento,
  movimientos por día, barra de categoría (con su crecimiento), franja de Entró y Salió, selector
  Gasto o Ingreso, filtro en chips, teclado numérico, estado vacío, la confirmación con Deshacer
  (`ConfirmacionConDeshacer`) y el gasto día a día (`GastoDiaADia`, dibujado con `Canvas`). Para los topes:
  `BarraDelTope`, `AvisoDeTope`, `BotonPrincipal` (también destructivo, para Borrar), y en `Monto.kt` la
  línea del monto y su aviso, que comparten Registro y la hoja.

## Qué no se hace aquí

- No se importa Room ni nada de `datos`: la interfaz ve el dominio y los puertos; las apps cablean.
- Los colores, la tipografía y las formas salen del tema; nada de valores sueltos en las pantallas.
- Una sola implementación por pieza: si una pantalla necesita una variante, la pieza recibe un
  parámetro; no se copia.
