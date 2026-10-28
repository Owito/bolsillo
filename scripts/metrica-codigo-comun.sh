#!/usr/bin/env bash
# Intención I-07: proporción de líneas de Kotlin en código común frente al total del código de la app.
# Cuenta líneas no vacías de los .kt de producción (sin pruebas ni build). Imprime el resultado y,
# si existe $GITHUB_STEP_SUMMARY, lo agrega al resumen del CI. No falla el build: la meta (85 %) se
# mide en cada entrega y el valor queda registrado.
set -euo pipefail

raiz="$(cd "$(dirname "$0")/.." && pwd)"
cd "$raiz"

contar() {
    # Lee rutas de archivo por la entrada estándar y suma sus líneas no vacías.
    local total=0 n
    while IFS= read -r archivo; do
        n=$(grep -cve '^[[:space:]]*$' "$archivo" || true)
        total=$((total + n))
    done
    echo "$total"
}

produccion() {
    find . -path ./build -prune -o -path '*/build/*' -prune -o -path ./docs -prune -o \
        -type f -name '*.kt' -path '*/src/*Main/*' -print
}

comun=$(produccion | grep '/src/commonMain/' | contar)
total=$(produccion | contar)

if [ "$total" -eq 0 ]; then
    porcentaje="0.0"
else
    porcentaje=$(awk -v c="$comun" -v t="$total" 'BEGIN { printf "%.1f", (c * 100) / t }')
fi

meta="85.0"
estado=$(awk -v p="$porcentaje" -v m="$meta" 'BEGIN { print (p + 0 >= m + 0) ? "cumple" : "por debajo de la meta" }')

echo "Código común (I-07): $comun de $total líneas de Kotlin de producción = $porcentaje % ($estado; meta $meta %)"

if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
    {
        echo "### Código común (intención I-07)"
        echo ""
        echo "| Líneas en commonMain | Líneas de producción | Proporción | Meta |"
        echo "|---:|---:|---:|---:|"
        echo "| $comun | $total | $porcentaje % | $meta % |"
    } >> "$GITHUB_STEP_SUMMARY"
fi
