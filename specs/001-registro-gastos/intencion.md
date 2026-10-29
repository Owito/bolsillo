# Intención mínima: registro de gastos sin conexión

Paso 1 del ciclo de software regenerativo (primero la intención, después la spec). No es la spec: no
hay historias en Gherkin, ni requisitos funcionales, ni plan. Cada enunciado dice **dónde aplica**
(alcance), **qué debe seguir siendo cierto** (invariante, medible) y **por qué** (razón, con su fuente
o ❓ si nadie la sabe todavía). Primero va lo que nunca debe pasar.

Fuente de la intención: el aporte del Grupo 7 en el foro de Ideación de Énfasis en Programación Móvil
(publicado el 28-oct-2026) y el enunciado del proyecto del curso.

## Lo que nunca debe pasar

**I-01. Ningún movimiento registrado se pierde.**
- Alcance: el almacenamiento local de la app.
- Invariante: después de cerrar la app, reiniciar el teléfono o instalar una versión nueva encima, el
  historial es idéntico al de antes (mismos movimientos, montos, categorías y fechas).
- Razón: el teléfono guarda la única copia, porque no hay servidor. Perder un mes de registros
  destruye el hábito que la app quiere crear.

**I-02. Los datos no salen del teléfono.**
- Alcance: toda la app, en Android y en iOS.
- Invariante: la app no hace ninguna petición de red; en Android el manifiesto final no declara el
  permiso `INTERNET`.
- Razón: es la promesa del aporte ("los datos de gastos son personales y no tienen por qué salir del
  teléfono") y el enunciado sugiere una arquitectura standalone, sin servidor.

**I-03. El dinero no se descuadra.**
- Alcance: montos, balance, totales por categoría y topes.
- Invariante: los montos son pesos colombianos enteros y mayores que cero; el balance de un mes es
  exactamente la suma de sus ingresos menos la suma de sus gastos, sin redondeos.
- Razón: la aritmética con decimales binarios descuadra centavos y un resumen que no cuadra pierde la
  confianza del usuario. 🟡 Que baste con pesos enteros (sin centavos) es supuesto nuestro: ❓ confirmar
  con el grupo.

**I-04. Superar un tope nunca impide registrar.**
- Alcance: el tope mensual por categoría.
- Invariante: si los gastos del mes en una categoría pasan su tope, la app lo muestra, pero el gasto
  se guarda igual.
- Razón: registrar es lo que la app protege; un bloqueo enseña a dejar de anotar. El tope viene de la
  app de referencia Wallet (aporte del foro).

## Lo que la app garantiza

**I-05. Un gasto se registra en máximo tres pasos desde la pantalla de inicio.**
- Alcance: el flujo de registro.
- Invariante: desde inicio, un gasto queda guardado con a lo sumo tres interacciones (por ejemplo,
  abrir el registro, escribir el monto, elegir la categoría).
- Razón: objetivo específico 4 del aporte; la rapidez para registrar es lo que más valoran los
  usuarios de las apps de referencia.

**I-06. El mes es el mes calendario de Colombia.**
- Alcance: balance mensual, historial por mes, totales y topes.
- Invariante: un movimiento hecho a las 11:30 p. m. del último día del mes, hora de Bogotá, cuenta en
  ese mes, sin importar la zona horaria del teléfono.
- Razón: los cálculos por mes con fechas en UTC corren los movimientos de la noche al día siguiente
  (falla conocida en otro proyecto propio con agenda).

**I-07. Una sola base de código para Android e iOS.**
- Alcance: el código Kotlin del proyecto.
- Invariante (SLI + SLO): proporción de líneas de Kotlin en código común frente al total; al menos
  85 % en cada entrega.
- Razón: objetivo específico 3 del aporte; es lo que justifica el enfoque multiplataforma.

**I-08. El balance del mes es lo primero que se ve.**
- Alcance: la pantalla de inicio.
- Invariante (SLI + SLO): tiempo desde abrir la app hasta ver el balance del mes. ❓ El umbral se fija
  después de medir en el teléfono de pruebas; no se inventa antes.
- Razón: la vista del mes como pantalla principal viene de la app de referencia Registro Contable.

## Restricciones duras ya conocidas

- Kotlin Multiplatform y Compose Multiplatform, propuesto a la tutora el 28-oct-2026 en lugar de Ionic
  (❓ pendiente su respuesta). Si exige Ionic, cambia la cáscara; I-01 a I-06 no dependen del framework.
- Sin servidor, sin cuentas y sin conexión con bancos (enunciado y aporte).
- Entregas del curso: 10-nov (diseño), 24-nov (navegación completa y al menos 70 % de los requisitos,
  con APK) y 8-dic (todo, con video y sustentación).

## Dudas de intención (❓)

1. ¿Se pueden editar y borrar movimientos? ¿Con confirmación o con "deshacer"?
2. ¿Los ingresos llevan categoría, o solo los gastos?
3. ¿Las categorías son fijas (mercado, transporte, servicios, salud, ocio, otros) o el usuario crea
   las suyas?
4. ¿Respaldo? Sin red, la única vía es exportar un archivo que el usuario guarda donde quiera. ¿Entra en
   el alcance? ¿Se permite la copia de seguridad del sistema operativo, o choca con I-02?
5. ¿Una sola moneda (COP)?
