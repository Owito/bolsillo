package com.owito.bolsillo.ui.tema

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import java.io.File
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * El tema es `docs/diseno/tokens/cuenta-clara.json`, la fuente única: los colores, los roles de
 * Material 3 y los propios, la tipografía, las medidas y el movimiento se leen del JSON y se
 * comparan con lo que usa la app. Si alguien cambia un token en un lado y no en el otro, falla.
 */
class TokensTest {

    private val json = File("../docs/diseno/tokens/cuenta-clara.json").readText()

    private fun hex(c: Color) =
        "#%02X%02X%02X".format((c.red * 255).roundToInt(), (c.green * 255).roundToInt(), (c.blue * 255).roundToInt())

    /** Cada token de color con el valor que tiene en el tema. */
    private fun porToken(c: ColoresDeBolsillo): Map<String, Color> = mapOf(
        "fondo" to c.fondo,
        "superficie" to c.superficie,
        "superficie-alta" to c.superficieAlta,
        "linea" to c.linea,
        "tinta" to c.tinta,
        "tinta-suave" to c.tintaSuave,
        "barra-neutra" to c.barraNeutra,
        "marca" to c.marca,
        "sobre-marca" to c.sobreMarca,
        "sobre-marca-suave" to c.sobreMarcaSuave,
        "accion" to c.accion,
        "sobre-accion" to c.sobreAccion,
        "ingreso" to c.ingreso,
        "alerta" to c.alerta,
        "alerta-contenedor" to c.alertaContenedor,
        "sobre-alerta-contenedor" to c.sobreAlertaContenedor,
        "fallo" to c.fallo,
        "cat-mercado" to c.catMercado,
        "cat-mercado-fondo" to c.catMercadoFondo,
        "cat-transporte" to c.catTransporte,
        "cat-transporte-fondo" to c.catTransporteFondo,
        "cat-servicios" to c.catServicios,
        "cat-servicios-fondo" to c.catServiciosFondo,
        "cat-salud" to c.catSalud,
        "cat-salud-fondo" to c.catSaludFondo,
        "cat-ocio" to c.catOcio,
        "cat-ocio-fondo" to c.catOcioFondo,
        "cat-otros" to c.catOtros,
        "cat-otros-fondo" to c.catOtrosFondo,
    )

    /** El bloque `"nombre": { ... }` del JSON, sin las llaves de afuera. */
    private fun bloque(nombre: String): String {
        val inicio = json.indexOf("\"$nombre\": {")
        assertTrue(inicio >= 0, "No está el bloque $nombre en cuenta-clara.json")
        var profundidad = 0
        var i = json.indexOf('{', inicio)
        val desde = i + 1
        while (true) {
            when (json[i]) {
                '{' -> profundidad++
                '}' -> if (--profundidad == 0) return json.substring(desde, i)
            }
            i++
        }
    }

    /** Pares `"clave": "valor"` de un bloque plano (material3, propios). */
    private fun pares(nombre: String): Map<String, String> =
        Regex(""""([A-Za-z0-9-]+)": "([a-z-]+)"""").findAll(bloque(nombre)).associate { it.groupValues[1] to it.groupValues[2] }

    @Test
    fun losColoresDelTemaSonLosDeCuentaClara() {
        val patron = Regex(""""([a-z-]+)": \{ "claro": "(#[0-9A-Fa-f]{6})", "oscuro": "(#[0-9A-Fa-f]{6})"""")
        val tokens = patron.findAll(bloque("color")).associate { it.groupValues[1] to (it.groupValues[2] to it.groupValues[3]) }
        val claro = porToken(ColoresClaro)
        val oscuro = porToken(ColoresOscuro)
        assertEquals(tokens.keys, claro.keys, "Los tokens de color de cuenta-clara.json y los del tema no coinciden")
        tokens.forEach { (nombre, valores) ->
            assertEquals(valores.first.uppercase(), hex(claro.getValue(nombre)), "$nombre en claro")
            assertEquals(valores.second.uppercase(), hex(oscuro.getValue(nombre)), "$nombre en oscuro")
        }
        println("  ${tokens.size} tokens de color iguales en claro y en oscuro")
    }

    @Test
    fun elEsquemaDeMaterialSigueElMapeoDelJson() {
        val roles: Map<String, (ColorScheme) -> Color> = mapOf(
            "primary" to { it.primary },
            "onPrimary" to { it.onPrimary },
            "primaryContainer" to { it.primaryContainer },
            "onPrimaryContainer" to { it.onPrimaryContainer },
            "background" to { it.background },
            "onBackground" to { it.onBackground },
            "surface" to { it.surface },
            "onSurface" to { it.onSurface },
            "onSurfaceVariant" to { it.onSurfaceVariant },
            "surfaceContainerLowest" to { it.surfaceContainerLowest },
            "surfaceContainerHigh" to { it.surfaceContainerHigh },
            "outline" to { it.outline },
            "outlineVariant" to { it.outlineVariant },
            "tertiary" to { it.tertiary },
            "tertiaryContainer" to { it.tertiaryContainer },
            "onTertiaryContainer" to { it.onTertiaryContainer },
            "error" to { it.error },
            "onError" to { it.onError },
        )
        val mapeo = pares("material3")
        assertEquals(mapeo.keys, roles.keys, "Roles de Material 3 del JSON sin probar o de más")
        listOf(ColoresClaro, ColoresOscuro).forEach { colores ->
            val esquema = colores.aEsquemaMaterial()
            val tokens = porToken(colores)
            mapeo.forEach { (rol, token) ->
                assertEquals(hex(tokens.getValue(token)), hex(roles.getValue(rol)(esquema)), "$rol (${if (colores.oscuro) "oscuro" else "claro"})")
            }
        }
    }

    @Test
    fun losRolesPropiosSiguenElJson() {
        val roles: Map<String, (ColoresDeBolsillo) -> Color> = mapOf(
            "ingreso" to { it.ingreso },
            "gasto" to { it.gasto },
            "alertaTope" to { it.alertaTope },
            "foco" to { it.foco },
            "barraNeutra" to { it.barraNeutra },
            "tarjetaMes" to { it.tarjetaMes },
            "sobreTarjetaMes" to { it.sobreTarjetaMes },
            "sobreTarjetaMesSuave" to { it.sobreTarjetaMesSuave },
        )
        val mapeo = pares("propios")
        assertEquals(mapeo.keys, roles.keys)
        listOf(ColoresClaro, ColoresOscuro).forEach { colores ->
            val tokens = porToken(colores)
            mapeo.forEach { (rol, token) -> assertEquals(tokens.getValue(token), roles.getValue(rol)(colores), rol) }
        }
    }

    @Test
    fun cadaCategoriaTieneSuColorYSuTinteDistintos() {
        listOf(ColoresClaro, ColoresOscuro).forEach { colores ->
            val deCategorias = com.owito.bolsillo.dominio.Categoria.entries.map { colores.de(it) }
            assertEquals(6, deCategorias.map { it.color }.toSet().size, "Dos categorías comparten color")
            assertEquals(6, deCategorias.map { it.fondo }.toSet().size, "Dos categorías comparten tinte")
        }
    }

    @Test
    fun laTipografiaEsLaDeCuentaClara() {
        val roles = bloque("roles")
        val tipografia = tipografiaCon(FontFamily.Default).porRol()
        val delJson = Regex(""""([a-z-]+)": \{ "familia": "manrope"[^\n]*""").findAll(roles).associate { it.groupValues[1] to it.value }
        assertEquals(delJson.keys, tipografia.keys, "Roles tipográficos del JSON y del tema")
        delJson.forEach { (rol, linea) ->
            val estilo = tipografia.getValue(rol)
            fun numero(clave: String) = Regex(""""$clave": ([0-9.]+)""").find(linea)!!.groupValues[1].toDouble()
            assertEquals(numero("peso").toInt(), estilo.fontWeight!!.weight, "$rol: peso")
            assertEquals(numero("tamano") * 16, estilo.fontSize.value.toDouble(), 0.001, "$rol: tamaño en sp")
            assertEquals(numero("interlinea"), estilo.lineHeight.value.toDouble(), 0.001, "$rol: interlínea")
            val espaciado = Regex(""""espaciado": "(-?[0-9.]+)em"""").find(linea)?.groupValues?.get(1)?.toDouble() ?: 0.0
            assertEquals(espaciado, estilo.letterSpacing.value.toDouble(), 0.0001, "$rol: espaciado")
            val tabulares = linea.contains("tnum")
            assertEquals(if (tabulares) "tnum" else null, estilo.fontFeatureSettings, "$rol: cifras tabulares")
        }
        fun tope(rol: String) = Regex(""""tope": "([0-9.]+)vw"""").find(delJson.getValue(rol))!!.groupValues[1].toFloat() / 100
        assertEquals(tope("saldo"), TipografiaDeBolsillo.TOPE_SALDO, 0.0001f)
        assertEquals(tope("cifra-grande"), TipografiaDeBolsillo.TOPE_CIFRA_GRANDE, 0.0001f)
        println("  ${delJson.size} roles tipográficos iguales al JSON")
    }

    @Test
    fun lasMedidasYElMovimientoSonLosDelJson() {
        fun px(nombre: String) = Regex(""""$nombre": \{ "valor": "([0-9]+)px"""").find(json)!!.groupValues[1].toFloat()
        val medidas = mapOf(
            "margen" to Medidas.margen, "fila" to Medidas.fila, "chip" to Medidas.chip, "accion" to Medidas.accion,
            "barra" to Medidas.barra, "tecla" to Medidas.tecla, "radio-tarjeta" to Medidas.radioTarjeta,
            "radio-control" to Medidas.radioControl, "borde" to Medidas.borde, "foco-anillo" to Medidas.focoAnillo,
        )
        medidas.forEach { (nombre, valor) -> assertEquals(px(nombre), valor.value, nombre) }
        val pasos = Regex(""""pasos": \[([0-9, ]+)]""").find(json)!!.groupValues[1].split(",").map { it.trim().toFloat() }
        assertEquals(pasos, listOf(Medidas.e1, Medidas.e2, Medidas.e3, Medidas.e4, Medidas.e5, Medidas.e6).map { it.value })
        fun ms(nombre: String) = Regex(""""$nombre": \{ "valor": "([0-9]+)ms"""").find(json)!!.groupValues[1].toInt()
        assertEquals(ms("toque"), Movimiento.TOQUE)
        assertEquals(ms("corte"), Movimiento.CORTE)
        assertEquals(ms("entrada"), Movimiento.ENTRADA)
        assertEquals(ms("grafico"), Movimiento.GRAFICO)
    }
}
