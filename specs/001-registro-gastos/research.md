# Investigación y decisiones: registro de gastos sin conexión

Resumen de las decisiones de la bitácora (`descubrimiento.md`), agrupadas por tema. No la reemplaza: cada fila
remite a su `D-NN`, donde están la evidencia, la verificación y las condiciones de revisión. Las decisiones que
una posterior reemplazó se marcan "reemplazada por". D-22 (sin topes en la primera tajada) quedó superada por S10;
D-40, D-51 y D-60 no son decisiones sino tablas de escenario a prueba, y pasaron a la `Evaluación` de cada
escenario en `spec.md`.

## 1. Toolchain y plataforma

| Decisión | Por qué | Descartado | Fuente |
|---|---|---|---|
| Kotlin 2.3.21, AGP 8.13.2 (Gradle 8.14.3), Compose Multiplatform 1.11.1, lifecycle 2.10.0, Room 2.8.4, KSP 2.3.11 (vía A) | compilan juntas en esta máquina; llegar al 10 y al 24-nov sin pelear con el toolchain | vía B (Kotlin 2.4.21, AGP 9.4.1, CMP 1.12.2): AGP 9 choca con el plugin multiplataforma; diferida, no descartada (revisar después del 24-nov) | D-01 |
| Kotlin Multiplatform aprobado por la tutora; plan B en Ionic descartado | la tutora respondió el 28-oct que no hay inconveniente | Ionic con Capacitor | D-27 |
| Paquetes y `applicationId` bajo `com.owito.bolsillo` | prefijo del autor en GitHub; "Bolsillo" es nombre de trabajo | | D-02 |
| Guía versionada en `AGENTS.md`, una por módulo, sin menciones a herramientas que generen código | quien llegue sin contexto encuentra qué hay y qué no se rompe | | D-05 |
| iOS en CI solo a mano y al integrar a `main` | en un repo privado los minutos de macOS cuentan con multiplicador | correrlo en cada PR | D-25 |
| I-07 se mide con un script en el CI y no detiene el build | la meta (85 %) se revisa en cada entrega; 95,8 % al cerrar S5, 97,5 % en S10, 97,8 % en S11 | un umbral que rompa el build | D-26 |
| Navegación propia con una pila de pantallas | cinco destinos no justifican una librería; su versión compatible con CMP 1.11.1 quedó sin averiguar | navegación de Compose Multiplatform | D-18 |

## 2. Datos, persistencia y migraciones

| Decisión | Por qué | Descartado | Fuente |
|---|---|---|---|
| Sin permiso `INTERNET` desde el primer día | un permiso que nunca existió no se olvida quitar (I-02) | declararlo "por si acaso" | D-03 |
| I-02 como tarea de Gradle sobre el manifiesto fusionado, enganchada a `assemble` y `check` | una librería puede traer el permiso por la fusión; se comprobó que falla con el permiso agregado a mano | buscar el texto en el manifiesto propio | D-14 |
| Copia de seguridad del sistema sin decidir; rige el valor por defecto de Android | `allowBackup="false"` decidía en silencio la duda 4 de la intención | fijarlo sin decisión de Carlos y el grupo | D-04 |
| Categorías como `enum` con slug estable, sin tabla | mientras sean fijas no hace falta sembrarlas; renombrar el nombre visible no exige migración | tabla de categorías con siembra idempotente | D-09 |
| Instante en dos columnas (segundos y nanosegundos) | lo leído es exactamente lo guardado (I-01) | una columna en milisegundos; texto ISO | D-12 |
| Entidades y DAO `internal`; la base pública; `kotlinx-datetime` como `api` del dominio | fuera de `datos` solo salen tipos del dominio; `ui` nunca ve Room | | D-13 |
| Lecturas y escrituras síncronas en el hilo de la interfaz | base local de pocos cientos de filas; no se notó demora en el emulador | despachador de fondo (entra si I-08 muestra demora) | D-20 |
| Constancia del aviso del tope en la fila del tope (mes y movimiento que avisó) | sobrevive al cierre; Deshacer sabe si fue ese gasto | tabla aparte de avisos; guardarla en memoria; guardar solo el mes | D-44 |
| Migración 1 a 2 escrita a mano, nunca destructiva; `MIGRACIONES` compartida por la app y las pruebas | I-01 al instalar encima; el SQL queda a la vista y se valida contra el esquema exportado | `AutoMigration` (igual de válida); migración destructiva (prohibida) | D-45 |
| Editar con `actualizar` por identificador y `deId`, sin cambiar el esquema | corregir nunca crea; la base sigue en la versión 2 | `@Upsert`; un `UPDATE` de tres columnas | D-55 |

## 3. Dominio del dinero y del tiempo

| Decisión | Por qué | Descartado | Fuente |
|---|---|---|---|
| Un monto tiene de 1 a 12 dígitos (hasta 999.999.999.999) | ninguna suma razonable de un mes desborda un `Long` | `Long` sin tope | D-07 |
| Los ingresos llevan categoría, pero solo los gastos se reparten | la misma pantalla sirve para los dos tipos; "en qué se te va" no aplica a lo que entra | ingresos sin categoría | D-08 |
| Porcentajes en décimas por restos mayores | el pie del resumen siempre dice 100,0 % | redondear cada porcentaje por separado (99,9 o 100,1) | D-10 |
| La zona no es un parámetro: siempre `America/Bogota` | si fuera parámetro alguien pasaría la del teléfono (I-06) | | D-11 |
| Editar y borrar con Deshacer; seis categorías fijas; solo COP | decisión tomada y revisable para no frenar la construcción; se revierten sin tocar datos | esperar la respuesta del grupo | D-28 |
| El total del día separa lo que entró de lo que salió; nunca el neto | un día de pago escondía el gasto; cada suma es exacta y sigue al filtro | neto con signo; solo el gasto; neto con el gasto entre paréntesis | D-35 |
| Un solo mes elegido para toda la app, en memoria, que sigue al reloj y no pasa del actual | el mes se conserva al cambiar de sección y vuelve al actual al abrir la app | `rememberSaveable`; guardarlo en disco; detenerse en el mes del primer movimiento | D-36 |
| Registrar desde un mes anterior vuelve al mes actual | el movimiento cae en el mes del reloj; la confirmación hablaría de algo que no se ve | quedarse en el mes anterior | D-37 |
| Gasto acumulado del mes con un punto por día hasta hoy, alargado si el reloj se atrasó | su último punto siempre es el total de gastos del mes | | D-39 |

## 4. Interfaz y diseño

| Decisión | Por qué | Descartado | Fuente |
|---|---|---|---|
| Tocar la categoría guarda, vuelve a Inicio y ofrece Deshacer | tres interacciones (I-05); el botón Guardar del mockup sería la cuarta | botón Guardar; guardar y quedarse en Registro | D-06 |
| Escribir el monto es una sola interacción (teclado propio o texto de una vez) | la cuenta de I-05; accesibilidad con `SetText` e `InsertTextAtCursor` | | D-19 |
| Los movimientos no tienen descripción | ni HU-001 ni el modelo la piden | el texto de ejemplo del mockup | D-21 |
| Cursor fijo y confirmación sin temporizador | nada desaparece antes de que alguien lo lea (WCAG 2.2.1) | aviso que se va por tiempo | D-23 |
| Las barras del sistema siguen al tema en cada cambio | defecto visto en el emulador al pasar a claro con la app abierta | | D-24 |
| Dirección visual "Cuenta clara" en lugar de `final` | que se sienta como una app de finanzas (HU-009, I-09); contraste medido en los mockups | `final` (Cartel con Newsreader) | D-29 |
| Manrope en `.ttf` estáticos de google/fonts, con su SHA-256 | una sola familia con cifras tabulares, sin depender del navegador | derivar del `woff2`; la variable con `FontVariation` | D-30 (reemplaza a D-15) |
| El tema es `cuenta-clara.json` y `TokensTest` lo sostiene | fuente única de colores, roles, tipografía, medidas y movimiento | comparar con `final.json` | D-31 |
| Piezas por rol con una sola implementación; iconos del SVG de la dirección; contraste calculado desde el tema | variantes por parámetro, no por copia; nunca solo color | iconos de librería | D-32 (reemplaza a D-16 y D-17) |
| Lo que se apartó del mockup: mes sin flechas en Inicio al principio, fila "Gasto · 9:48", candado "Guardado solo en este teléfono", fecha como dato | cada cambio sirve a una HU o a I-05 e I-09 | botón para cambiar la fecha que no hace nada | D-33 |
| Las barras del Resumen crecen una vez al entrar y no con la escala de animación en cero | token `grafico` con curva estándar; sin animación infinita | curva de entrada del CSS; animar el ancho; reanimar al cambiar de mes | D-38 |
| El desplazamiento del marco vive en memoria | al recrear la actividad ninguna pantalla abre desplazada | guardar la navegación; un contenedor de estado por pantalla | D-42 (arregla D-41) |
| La confirmación con Deshacer se muestra en la pantalla donde se hizo la acción | editar desde el Historial vuelve al Historial | | D-57 |
| Lo aprendido al probar la interfaz: `hasVisualOverflow` no detecta recortes; la hoja modal mide la ventana de la prueba | las pruebas al 130 % miran el ancho del nodo y corren a 360 dp | | D-59 |

## 5. Topes

| Decisión | Por qué | Descartado | Fuente |
|---|---|---|---|
| Avisa el primer gasto del mes que deja la categoría estrictamente por encima del tope; una vez por tope y por mes | I-04 y "avisa una vez"; llegar justo al tope no avisa | cruce estricto antes y después; avisar en cada gasto; que bajar el tope reinicie | D-43 |
| El porcentaje del tope es entero y no dice 100 antes de llegar | coincide con el mockup (75, 82) | décimas; el piso | D-46 |
| Un mes terminado se compara con el tope de hoy, y se dice | no hay historia de topes | tabla con la historia; ocultar topes en meses anteriores | D-47 |
| La hoja del tope es una hoja modal de Material 3, con el teclado propio y el monto precargado como seleccionado | Atrás y tocar fuera cierran; el lector queda dentro | una capa propia o un destino de navegación; "Guardar tope" deshabilitado | D-48 |
| El aviso tras guardar va en la confirmación con Deshacer, con textos sin culpa y la barra pasada en naranja | informar sin alarmar (Wendel cap. 9, Knaflic cap. 4) | diálogo; rojo de alarma; "te pasaste" | D-49 |
| Dos defectos de construcción, cada uno con su prueba | `remember` con data class ocultaba el cambio del tope; "Fijar tope" bajaba pegado a la izquierda al 130 % | | D-50 |
| Inicio no muestra el estado del tope en "En qué se te va" | el mockup de Inicio no lo trae y no es trivial | | D-52 (pendiente) |

## 6. Edición

| Decisión | Por qué | Descartado | Fuente |
|---|---|---|---|
| Una corrección que deja la categoría en su tope o por debajo reinicia el aviso; editar avisa como registrar solo en el mes actual; borrar nunca avisa | el aviso no debe basarse en un dato que la persona acaba de corregir | retirar la constancia solo si se corrige el gasto que avisó; no tocarla; avisar por meses terminados; regla aparte para editar | D-53 |
| Editar abre Registro en modo edición; tocar la categoría guarda y la actual va marcada | un solo modelo de guardado (D-06); la tabla de transiciones del diseño lo dice | botón Guardar solo al editar; editar dentro de la hoja; guardar en cada tecla | D-54 |
| La hoja del movimiento: Editar arriba y Borrar al final, separado y con contorno | Fitts: separar la acción destructiva; borrar sin diálogo | diálogo de confirmación; Borrar lleno en rojo; icono de papelera | D-56 |
| El monto cargado como seleccionado vive en `MontoEnEdicion` para la hoja del tope y la edición | 18.500 y teclear 15800 debe dar 15.800 | estado local en cada pantalla | D-58 |

## 7. Lo que la bitácora deja abierto

| Tema | Estado | Fuente |
|---|---|---|
| Respaldo y copia de seguridad del sistema | sin decidir; duda 4 de la intención | D-04, D-28 |
| Pesos sin centavos | supuesto sin confirmar con el grupo | `intencion.md:31-33`, `descubrimiento.md:235` |
| Umbral de I-08 | sin medir en el teléfono de pruebas | D-20, S5, S10, S11 |
| TalkBack | nunca se corrió | D-34, D-41, D-52, D-59, D-61 |
| Modo avión y reinicio del teléfono | nunca se corrieron | S5 (`descubrimiento.md:228-229`) |
| Saldo sin desplazar a 360 dp | sin prueba ni captura | tabla de S11 (`descubrimiento.md:993`) |
| `versionCode` en 1 | revisar antes de entregar el APK | D-52, D-61 |
| Descripción del día que repite la fecha | defecto sin corregir | D-41, D-52 |
| Corregir un mes terminado no avisa | revisable con el grupo | D-53, D-61 |
| Neto del día y tope de hoy en meses anteriores | revisables con el grupo | D-35 (condiciones), D-47 |
