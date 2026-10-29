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

## Qué hay

- `tema/`: `ColoresDeBolsillo` (claro y oscuro, con los doce colores de categoría),
  `TipografiaDeBolsillo` (Manrope en `.ttf` estáticos 500, 600, 700 y 800 de google/fonts, SIL OFL
  1.1, licencia en `src/commonMain/composeResources/files/licencias`), `Medidas`, `Formas`, `Sombra`,
  `Movimiento` y `TemaDeBolsillo`.
- `AppBolsillo` (raíz), `Navegacion` (pila propia, sin librería), `EstadoDeBolsillo` y
  `DependenciasDeBolsillo` (lo que las apps inyectan), `MontoEnEdicion` y `Formato`.
- `pantallas/`: Inicio (con su estado vacío), Registro, Historial, Categorías y Resumen.
- `componentes/`: iconos propios (de `docs/diseno/mockups/cuenta-clara/iconos.svg`, prueba
  `IconosTest`), `MarcoDePantalla`, `BotonRegistrar`, `BarraDeNavegacion` y las piezas: tarjeta del
  mes, selector de mes (`SelectorDeMes` con `MesDePantalla`), chip de categoría, fila de movimiento,
  movimientos por día, barra de categoría (con su crecimiento), franja de Entró y Salió, selector
  Gasto o Ingreso, filtro en chips, teclado numérico, estado vacío, la confirmación con Deshacer y el
  gasto día a día (`GastoDiaADia`, dibujado con `Canvas`).

## Qué no se hace aquí

- No se importa Room ni nada de `datos`: la interfaz ve el dominio y los puertos; las apps cablean.
- Los colores, la tipografía y las formas salen del tema; nada de valores sueltos en las pantallas.
- Una sola implementación por pieza: si una pantalla necesita una variante, la pieza recibe un
  parámetro; no se copia.
