# dominio

Kotlin puro, 100 % `commonMain`: dinero, movimientos, categorías, el mes de Bogotá y el balance, más
los puertos que implementa `datos`.

## Invariantes (cada una anclada a una prueba en `src/commonTest`)

- I-03: un monto es un `Long` de pesos mayor que cero; el balance del mes es la suma exacta de
  ingresos menos la de gastos.
- I-06: el mes de un movimiento se calcula en America/Bogota, no en UTC ni en la zona del teléfono.

## Qué no se hace aquí

- No se importa Room, Compose, corrutinas ni nada de una plataforma: el módulo no los declara.
- Los puertos son síncronos a propósito; quien llama elige dónde corre.
