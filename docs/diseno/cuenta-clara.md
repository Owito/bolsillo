# Rediseño "Cuenta clara": que Bolsillo se sienta como una app de finanzas personales

Historia: HU-009 (Azure DevOps #586). Pedido del 29-oct-2026: "me gustaria que se sienta como una
aplicacion de finanzas personales, ese UI no es lo mas visual". Tokens: [`tokens/cuenta-clara.json`](tokens/cuenta-clara.json).
Reemplaza a la dirección `final` (Cartel con Newsreader), que se conserva como registro en
[`direcciones.md`](direcciones.md).

Marcas: ✅ verificado · 🟡 inferido · ❓ no se sabe.

## 1. Por qué cambiar

La dirección `final` pasó contraste y verificaciones, pero se lee como la primera página de un
periódico: serif de titular, retícula a la vista, cero color por categoría, cero tarjetas, y un ranking
cuyo "gráfico" es un bloque con el número 1. Cumple, pero no se parece a ninguna app de plata.

| Fuente (O'Reilly Learning, leída el 29-oct-2026) | Qué dice, en paráfrasis | Qué cambia |
|---|---|---|
| Yablonski, *Laws of UX*, 2.ª ed., cap. 1 (Jakob) | la gente pasa casi todo su tiempo en otras apps y espera que la nueva funcione igual; conviene partir de las convenciones y desviarse solo con un argumento y prueba con usuarios | estructura de app financiera: tarjeta de saldo arriba, movimientos por día con icono de categoría, barra inferior, botón flotante |
| Yablonski, cap. 7 (estética-usabilidad) y cap. 8 (Von Restorff) | lo que se ve cuidado se percibe más fácil de usar; lo distinto se recuerda, pero un solo énfasis por pantalla y sin depender del color | la tarjeta del mes es el único bloque de color fuerte |
| Yablonski, cap. 2 (Fitts) y cap. 10 (Doherty) | objetivos táctiles de 48 dp o más con 8 dp de separación; respuesta en menos de 400 ms | teclas de 56 dp con 8 dp entre ellas; guardado inmediato con aviso y Deshacer |
| Tidwell y otros, *Designing Interfaces*, 3.ª ed., cap. 5 | una sola familia sans; base apagada con uno o dos acentos; el color nunca va solo | Manrope en toda la app; verde de acción y naranja de tope como únicos acentos; color de categoría siempre con icono y nombre |
| Tidwell, cap. 6 | lo útil en los primeros 100 px; registro con la mínima escritura; tarjetas para colecciones | saldo arriba; teclado propio y categoría por toque; topes en tarjetas |
| Tidwell, cap. 9 | ordenar por valor; etiquetas directas; el gráfico se lee sin tocarlo | barras ordenadas de mayor a menor con el valor escrito |
| Tidwell, cap. 11 | diseñar el sistema antes que las pantallas | tokens como fuente única, que alimentan los mockups y el tema de Compose |
| Knaflic, *Storytelling with Data*, caps. 2 a 5 | barra horizontal en vez de dona o torta; un acento y el resto en gris; sin leyenda; título que concluye; naranja o azul antes que rojo y verde | resumen con barras ordenadas, la mayor en su color y las demás en gris; títulos como "Mercado se lleva el 45 %" |
| Wendel, *Designing for Behavior Change*, 2.ª ed., caps. 2, 4, 9 y 10 | la conducta habitual necesita una señal, una reacción y poca fricción; nada que dependa de que la persona no se dé cuenta; castigar hace abandonar; los compromisos que la persona se pone funcionan mejor | registro siempre igual en tres toques; topes que pone la persona y avisan sin bloquear, con texto informativo; sin rachas ni puntos |

Fichas completas: repositorio del sistema agéntico, `fuentes/fichas/` (yablonski, tidwell, knaflic,
wendel). Notas de aplicación con 28 a 40 reglas cada una: `C:\Users\fgogu\apuntes\diseno-interfaz-movil\`
(fuera del repositorio).

## 2. Decisiones y lo descartado

| Decisión | Por qué | Descartado |
|---|---|---|
| Estructura de app financiera (Jakob) | se entiende sin aprenderla | mantener Cartel con más color: seguía rompiendo la convención en la estructura |
| Una sola sans (Manrope), cifras tabulares | Tidwell cap. 5; los montos se alinean por la unidad | Newsreader para las cifras (dos familias) e Inter (la sans de plantilla) |
| Verde de marca profundo en la tarjeta del mes y verde saturado de acción | color de la plata; se distingue del morado, el rojo y el amarillo de las billeteras más usadas | degradado violeta de plantilla; azul de banco genérico |
| Gasto en tinta, ingreso en verde con signo + | gastar no es un error; el color nunca va solo | gasto en rojo (culpa, y rojo y verde juntos fallan con daltonismo) |
| Tope superado en naranja con texto informativo | Knaflic cap. 4 y Wendel cap. 9 | rojo de alarma y "te pasaste" |
| Gasto por categoría en barras horizontales ordenadas, la mayor en su color y el resto en gris | Knaflic caps. 2 y 4, Tidwell cap. 9 | dona (la convención de muchas apps, pero el ojo compara mal los arcos) y todas las barras de color (seis acentos compiten) |
| El color de categoría vive en el icono (círculo con tinte) en todas las pantallas | identidad consistente (Tidwell cap. 9) sin convertir cada gráfico en arcoíris | colores de categoría solo en el resumen |
| Ingresos contra gastos como dos cifras grandes con una frase que concluye | Knaflic cap. 2: con dos números basta el texto | gráfico de dos barras o dona partida |
| Gasto día a día como línea acumulada con etiqueta solo al final | Knaflic caps. 2 y 4 | 30 barras finas; marcadores en cada punto |
| Estilo plano: tarjetas por color, una sola sombra (el botón flotante) | Tidwell cap. 5 | sombras en todas las tarjetas |
| Botón flotante "Registrar" sobre la barra inferior, en las cuatro secciones | I-05 cuenta los pasos desde Inicio; Fitts: zona del pulgar | botón de ancho completo encima de la barra (ocupaba una fila entera en cada pantalla) |
| Tocar la categoría guarda (D-06 se mantiene) | tres toques: abrir, monto, categoría | botón Guardar aparte (cuarto toque) |

## 3. Pantallas (contenido de los mockups)

Datos de ejemplo, ilustrativos: jueves 29 de octubre de 2026.

- Ingreso del mes: $ 3.200.000 (Otros, día 1).
- Gastos del mes por categoría: Mercado $ 642.300 (45,0 %), Servicios $ 298.000 (20,9 %), Transporte
  $ 186.400 (13,1 %), Ocio $ 164.900 (11,5 %), Salud $ 95.000 (6,6 %), Otros $ 41.200 (2,9 %); total
  $ 1.427.800 (porcentajes por restos mayores: suman 100,0 %).
- Saldo: $ 1.772.200. Gastaste el 45 % de lo que entró.
- Topes que puso la persona: Mercado $ 600.000 (lleva $ 642.300: $ 42.300 por encima), Transporte
  $ 250.000 (75 %), Ocio $ 200.000 (82 %). Servicios, Salud y Otros sin tope.
- Movimientos recientes: hoy 29, Mercado − $ 54.300 (13:15) y Transporte − $ 18.500 (9:48); ayer 28,
  Ocio − $ 32.000 (20:30) y Salud − $ 45.000 (11:05).

| Pantalla | Qué lleva |
|---|---|
| Inicio | Cabecera con el mes (‹ Octubre 2026 ›). Tarjeta del mes: "Saldo de octubre", la cifra, ingresos y gastos dentro de la tarjeta con flecha y signo, la cinta del avance del mes ("Día 29 de 31") y el candado con "Guardado solo en este teléfono". Bloque "En qué se te va" con las tres categorías mayores (icono, nombre, monto, barra corta) y enlace "Ver resumen". Bloque "Movimientos" agrupado por día (Hoy, Ayer) con enlace "Ver todo". Botón flotante "Registrar" y barra inferior (Inicio, Historial, Resumen, Categorías). |
| Inicio sin movimientos | Tarjeta del mes en $ 0 con "Noviembre empieza en limpio" (comienzo nuevo, Wendel cap. 10) y un estado vacío que señala el botón Registrar, sin ilustración decorativa. |
| Registro | Cierre (X) y "Nuevo gasto". Selector Gasto o Ingreso en píldora. Monto grande con cursor. "Hoy, 29 oct" como dato por defecto. Rejilla de seis categorías (icono en círculo de su color y nombre) con la indicación "Toca la categoría y queda guardado". Teclado propio 1 a 9, 000, 0 y borrar, teclas de 56 dp con 8 dp entre ellas. |
| Historial | Título y mes. Franja con entró y salió del mes. Filtro Todos, Gastos, Ingresos. Lista agrupada por día con el total del día. |
| Categorías | "Topes de octubre". Una tarjeta por categoría: icono, nombre, "Llevas $ X de $ Y" con barra; si pasó el tope, la barra en naranja con una marca en el tope y el texto "$ 42.300 por encima del tope" más "Ajustar tope"; si no tiene tope, "Sin tope · $ 298.000 este mes" y "Fijar tope". |
| Resumen | Título y mes. "Te quedan $ 1.772.200" con entró y salió como cifras grandes. "Mercado se lleva el 45 % de tus gastos" con las seis barras ordenadas, la mayor en su color y las demás en gris, cada una con monto y porcentaje escritos. "Gasto día a día" como línea acumulada, sin cuadrícula, con la etiqueta "Hoy $ 1.427.800" al final y marcas de los días 1, 8, 15, 22 y 29. |

## 4. Cómo se verifica

Las mismas herramientas de `herramientas/` que midieron `final`, con `cuenta-clara` como dirección
estricta (cualquier falla termina con código 1): contraste WCAG 2.1 de todo texto contra su fondo
efectivo (4,5:1) y de los elementos gráficos marcados (3:1), anillo de foco recorriendo con Tab, sin
desborde ni texto recortado al 100 % y al 130 %, objetivos táctiles de 48 dp o más, la acción
principal visible sin desplazar y ningún contenido tapado por el botón flotante ni por la barra.
Resultados: `herramientas/resultados/contrastes-cuenta-clara.json` y `verificacion-cuenta-clara.json`.
