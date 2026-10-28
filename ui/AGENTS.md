# ui

Compose Multiplatform compartido: el tema de la dirección final (`docs/diseno/tokens/final.json`) y
las cinco pantallas (Inicio, Registro, Historial, Categorías, Resumen).

## Invariantes

- I-05: un gasto se registra en máximo tres interacciones desde Inicio (prueba de interfaz).
- Ningún contenido queda tapado por la acción principal ni por la barra de navegación: van en una zona
  fija inferior (`MarcoDePantalla`, un `Scaffold` con el muelle como barra inferior) y el contenido se
  desplaza por encima. Prueba: `MarcoTest`.
- Todo texto del tema llega a 4,5:1 (WCAG 2.1 AA) y al objetivo propio de 4,7:1 en claro y oscuro,
  medido también contra la retícula; los colores del tema son los de `final.json`. Prueba:
  `ContrasteTest`.
- Ingreso y gasto se distinguen con signo o ícono, no solo con color.

## Qué hay

- `tema/`: `ColoresDeBolsillo` (claro y oscuro), `TipografiaDeBolsillo` (Newsreader y JetBrains Mono
  en `.ttf` estáticos de google/fonts, SIL OFL 1.1, licencias en
  `src/commonMain/composeResources/files/licencias`), `Medidas`, `TemaDeBolsillo` y la retícula.
- `componentes/`: iconos propios (de `docs/diseno/mockups/iconos.svg`), `MarcoDePantalla`, la
  acción principal amarilla con sombra dura y la barra de navegación.

## Qué no se hace aquí

- No se importa Room ni nada de `datos`: la interfaz ve el dominio y los puertos; las apps cablean.
- Los colores, la tipografía y las formas salen del tema; nada de valores sueltos en las pantallas.
