# Bitácora de descubrimiento: registro de gastos

Paso 2 del ciclo (construir para descubrir). Aquí queda lo que se decidió, por qué y qué se descartó,
los supuestos que se cayeron y lo que empujó de vuelta. Es la procedencia que después pasa a
`research.md` cuando se extraiga la spec.

## 2026-10-28 · S0, esqueleto

### D-01 · Toolchain: vía A

```yaml
decision: toolchain/versiones
valor: Kotlin 2.3.21, AGP 8.13.2 (Gradle 8.14.3), Compose Multiplatform 1.11.1, lifecycle 2.10.0, Room 2.8.4, KSP 2.3.11
detonante: elección de Carlos el 28-oct-2026 ("Vía A, arranca con S0") sobre docs/PLAN-PASO2-construir.md §2
alternativas:
  - vía B, estable el 28-oct (Kotlin 2.4.21, AGP 9.4.1, CMP 1.12.2, lifecycle 2.11.0)   # diferida: AGP 9 choca con el plugin multiplataforma (gotcha pagado en owito-kmp)
evidencia: las mismas versiones compilan juntas en owito-kmp en esta máquina; versiones nuevas consultadas en Maven el 28-oct
invariante: llegar a las entregas del 10 y 24-nov sin pelear con el toolchain
condiciones: revisar después del Proyecto 2 (24-nov) o si una dependencia necesaria exige AGP 9
no_se_sabia: qué versión de la navegación de Compose Multiplatform es compatible con 1.11.1
aprobado_por: Carlos
fecha: 2026-10-28
```

### D-02 · Identificadores

- `applicationId` y paquetes bajo `com.owito.bolsillo` (dominio, datos, ui, android, escritorio). El
  prefijo es el del autor en GitHub; "Bolsillo" sigue siendo nombre de trabajo.

### D-03 · Sin permiso de internet desde el primer día

- El manifiesto no declara `INTERNET` (I-02). Descartado: declararlo "por si acaso" y quitarlo después;
  un permiso que nunca existió no se puede olvidar quitar.

### D-04 · La copia de seguridad del sistema queda sin decidir

- Se escribió `android:allowBackup="false"` y se quitó antes del primer commit: decidía en silencio la
  duda de intención 4 (¿la copia de seguridad del sistema choca con I-02?). Queda el valor por defecto
  de Android hasta que Carlos la resuelva.

### D-05 · Guía versionada en `AGENTS.md`

- La guía del repo y la de cada módulo van en `AGENTS.md` (Context Architecture). Ningún archivo
  versionado menciona herramientas de terceros que generen código.

## Supuestos por confirmar

- ❓ Pesos enteros sin centavos (I-03) con el grupo.
- ❓ Las cinco dudas de `intencion.md`.
