package com.owito.bolsillo.dominio

/**
 * Una corrección recién hecha sobre un movimiento ya registrado (HU-010): una [Edicion] o un
 * [Borrado]. Guarda lo necesario para deshacerla dejando todo como estaba: el movimiento de [antes] y
 * la constancia de aviso que tenía el tope de cada categoría que tocó ([constancias]; una categoría sin
 * tope no aparece).
 */
sealed interface Correccion {
    val antes: Movimiento
    val constancias: Map<Categoria, AvisoDado?>
}

/**
 * Una edición: el movimiento [antes] y [despues], con el mismo identificador y el mismo instante, y, si
 * el gasto corregido dejó su categoría por encima del tope por primera vez en el mes actual, el [aviso].
 */
data class Edicion(
    override val antes: Movimiento,
    val despues: Movimiento,
    val aviso: EstadoDelTope?,
    override val constancias: Map<Categoria, AvisoDado?>,
) : Correccion {
    init {
        require(antes.id == despues.id && antes.instante == despues.instante) {
            "Editar conserva el identificador y el instante: ${antes.id} ${antes.instante} y ${despues.id} ${despues.instante}"
        }
    }

    /** Si se guardó con los mismos valores: no se escribió nada. */
    val sinCambios: Boolean get() = antes == despues
}

/** Un borrado: el movimiento que se quitó, tal cual, para que Deshacer lo devuelva idéntico. */
data class Borrado(
    override val antes: Movimiento,
    override val constancias: Map<Categoria, AvisoDado?>,
) : Correccion

/**
 * Editar o borrar un movimiento ya registrado (HU-010, RF-09, D-28).
 *
 * Editar cambia el monto, el tipo y la categoría y conserva el identificador y el instante, así que el
 * movimiento sigue en su día y en su mes de Bogotá (I-06). El monto es [Dinero]: uno en cero o negativo
 * ni siquiera se puede construir (I-03). Borrar no pide confirmación; lo que devuelve permite deshacerlo
 * y que el movimiento vuelva idéntico (I-01).
 *
 * El aviso del tope (D-43, D-53) sigue la misma regla que al registrar, con dos agregados:
 * - Si una corrección deja una categoría en su tope o por debajo en el mes del movimiento y la
 *   constancia de aviso es de ese mes, se retira: el próximo gasto que lo pase vuelve a avisar. Si sigue
 *   por encima, la constancia se queda y no se repite el aviso.
 * - Una edición avisa como un registro (un gasto que deja su categoría por encima del tope en un mes en
 *   que no se había avisado), pero solo si el movimiento es del mes actual de Bogotá: el aviso habla del
 *   mes en curso ("llevas") y la constancia es una por tope (D-44), así que avisar por un mes que ya
 *   terminó borraría la del actual. Borrar nunca avisa.
 *
 * Deshacer devuelve el movimiento de antes y las constancias como estaban.
 */
class CorregirMovimiento(
    private val repositorio: RepositorioDeMovimientos,
    private val topes: RepositorioDeTopes,
    private val reloj: Reloj,
) {
    private val avisos = AvisosDeTope(repositorio, topes)

    /** Cambia el tipo, el monto y la categoría del movimiento [id]. Si no existe, es un error. */
    fun editar(id: String, tipo: TipoDeMovimiento, monto: Dinero, categoria: Categoria): Edicion {
        val antes = repositorio.deId(id) ?: throw NoSuchElementException("No existe un movimiento con id $id")
        val despues = antes.copy(tipo = tipo, monto = monto, categoria = categoria)
        val tocadas = setOf(antes.categoria, despues.categoria)
        val constancias = avisos.constancias(tocadas)
        if (despues == antes) return Edicion(antes, despues, null, constancias)

        repositorio.actualizar(despues)
        val mes = Mes.de(despues.instante)
        tocadas.forEach { avisos.reiniciarSiQuedaDentro(it, mes) }
        val aviso = if (mes == Mes.de(reloj.ahora())) avisos.avisarSiPasa(despues) else null
        return Edicion(antes, despues, aviso, constancias)
    }

    /** Borra el movimiento [id] sin pedir confirmación. Si no existe, es un error. */
    fun borrar(id: String): Borrado {
        val antes = repositorio.deId(id) ?: throw NoSuchElementException("No existe un movimiento con id $id")
        val constancias = avisos.constancias(setOf(antes.categoria))
        repositorio.borrar(id)
        avisos.reiniciarSiQuedaDentro(antes.categoria, Mes.de(antes.instante))
        return Borrado(antes, constancias)
    }

    /** Deshace una corrección recién hecha: el movimiento vuelve idéntico y las constancias, como estaban. */
    fun deshacer(correccion: Correccion) {
        when (correccion) {
            is Edicion -> if (!correccion.sinCambios) repositorio.actualizar(correccion.antes)
            is Borrado -> repositorio.guardar(correccion.antes)
        }
        avisos.restaurar(correccion.constancias)
    }
}

/**
 * La regla del aviso del tope (D-43, D-53) en un solo lugar, para registrar y para corregir. El tope
 * solo informa: estas funciones se llaman después de guardar, nunca antes (I-04).
 */
internal class AvisosDeTope(
    private val movimientos: RepositorioDeMovimientos,
    private val topes: RepositorioDeTopes,
) {
    /**
     * Si [movimiento] es un gasto que deja su categoría por encima del tope en su mes y en ese mes
     * todavía no se había avisado, guarda la constancia y devuelve cómo quedó el tope.
     */
    fun avisarSiPasa(movimiento: Movimiento): EstadoDelTope? {
        if (!movimiento.esGasto) return null
        val tope = topes.de(movimiento.categoria) ?: return null
        val mes = Mes.de(movimiento.instante)
        val estado = EstadoDelTope.de(tope, mes, movimientos.entre(mes.inicio(), mes.fin()))
        if (!estado.excedido || topes.avisoDe(movimiento.categoria)?.mes == mes) return null
        topes.guardar(tope, AvisoDado(mes, movimiento.id))
        return estado
    }

    /** Si [categoria] quedó en su tope o por debajo en [mes] y la constancia es de ese mes, la retira. */
    fun reiniciarSiQuedaDentro(categoria: Categoria, mes: Mes) {
        val tope = topes.de(categoria) ?: return
        if (topes.avisoDe(categoria)?.mes != mes) return
        if (!EstadoDelTope.de(tope, mes, movimientos.entre(mes.inicio(), mes.fin())).excedido) topes.guardar(tope, null)
    }

    /** La constancia de cada una de [categorias] que tiene tope, para poder devolverla al deshacer. */
    fun constancias(categorias: Set<Categoria>): Map<Categoria, AvisoDado?> =
        categorias.filter { topes.de(it) != null }.associateWith { topes.avisoDe(it) }

    /** Deja cada constancia como estaba, si la categoría sigue teniendo tope. */
    fun restaurar(constancias: Map<Categoria, AvisoDado?>) {
        constancias.forEach { (categoria, aviso) -> topes.de(categoria)?.let { topes.guardar(it, aviso) } }
    }
}
