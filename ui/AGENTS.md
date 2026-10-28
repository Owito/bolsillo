# ui

Compose Multiplatform compartido: el tema de la dirección final (`docs/diseno/tokens/final.json`) y
las cinco pantallas (Inicio, Registro, Historial, Categorías, Resumen).

## Invariantes

- I-05: un gasto se registra en máximo tres interacciones desde Inicio (prueba de interfaz).
- Ningún contenido queda tapado por la acción principal ni por la barra de navegación: van en una zona
  fija inferior y el contenido se desplaza por encima.
- Ingreso y gasto se distinguen con signo o ícono, no solo con color.

## Qué no se hace aquí

- No se importa Room ni nada de `datos`: la interfaz ve el dominio y los puertos; las apps cablean.
- Los colores, la tipografía y las formas salen del tema; nada de valores sueltos en las pantallas.
