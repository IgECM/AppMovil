package cl.duoc.proyectosemestralapp.dominio

sealed class OperacionInventario(open val cantidad: Int) {
    abstract fun calcularNuevoStock(stockActual: Int): Int

    protected fun validarEntrada(stockActual: Int) {
        require(stockActual >= 0) { "El stock actual no puede ser negativo." }
        require(cantidad > 0) { "La cantidad debe ser mayor que cero." }
    }
}

data class EntradaInventario(override val cantidad: Int) : OperacionInventario(cantidad) {
    override fun calcularNuevoStock(stockActual: Int): Int {
        validarEntrada(stockActual)
        return try {
            Math.addExact(stockActual, cantidad)
        } catch (excepcion: ArithmeticException) {
            throw IllegalArgumentException("La entrada supera el stock máximo permitido.", excepcion)
        }
    }
}

data class SalidaInventario(override val cantidad: Int) : OperacionInventario(cantidad) {
    override fun calcularNuevoStock(stockActual: Int): Int {
        validarEntrada(stockActual)
        require(cantidad <= stockActual) { "No hay suficiente stock disponible." }
        return stockActual - cantidad
    }
}

data class VentaInventario(override val cantidad: Int) : OperacionInventario(cantidad) {
    override fun calcularNuevoStock(stockActual: Int): Int {
        validarEntrada(stockActual)
        require(cantidad <= stockActual) { "No hay suficiente stock para completar la venta." }
        return stockActual - cantidad
    }
}

object FabricaOperacionInventario {
    fun crear(tipo: String, cantidad: Int): OperacionInventario {
        return when (tipo.trim().uppercase()) {
            "ENTRADA" -> EntradaInventario(cantidad)
            "SALIDA" -> SalidaInventario(cantidad)
            "VENTA" -> VentaInventario(cantidad)
            else -> throw IllegalArgumentException("Tipo de operación no reconocido.")
        }
    }
}
