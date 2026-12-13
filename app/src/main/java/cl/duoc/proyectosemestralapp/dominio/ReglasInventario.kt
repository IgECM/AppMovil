
package cl.duoc.proyectosemestralapp.dominio

data class DatosProducto(
    val codigo: String,
    val nombre: String,
    val descripcion: String,
    val categoria: String,
    val precio: String,
    val stock: String,
    val stockMinimo: String
)

object ReglasInventario {

    fun validarProductoPorCampo(datos: DatosProducto): Map<String, String> {
        val errores = mutableMapOf<String, String>()

        if (datos.codigo.isBlank()) {
            errores["codigo"] = "El código es obligatorio"
        }

        if (datos.nombre.isBlank()) {
            errores["nombre"] = "El nombre es obligatorio"
        }

        if (datos.categoria.isBlank()) {
            errores["categoria"] = "La categoría es obligatoria"
        }

        val precio = datos.precio.toIntOrNull()
        if (precio == null || precio < 0) {
            errores["precio"] = "El precio debe ser un número válido, y no negativo"
        }

        val stock = datos.stock.toIntOrNull()
        if (stock == null || stock < 0) {
            errores["stock"] = "El stock debe ser un número válido, y no negativo"
        }

        val stockMinimo = datos.stockMinimo.toIntOrNull()
        if (stockMinimo == null || stockMinimo < 0) {
            errores["stockMinimo"] = "El stock mínimo debe ser un número válido, y no negativo"
        }

        return errores
    }

    fun validarProducto(datos: DatosProducto): String? {
        return validarProductoPorCampo(datos).values.firstOrNull()
    }


    fun validarMovimiento(
        productoSeleccionado: Boolean,
        cantidad: String,
        stockActual: Int?,
        tipo: String
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()

        if (!productoSeleccionado) {
            errores["producto"] = "Selecciona un producto"
        }

        val unidades = cantidad.toIntOrNull()

        if (unidades == null || unidades <= 0) {
            errores["cantidad"] = "Ingresa una cantidad mayor que cero"
        } else if (tipo == "SALIDA" && stockActual != null && unidades > stockActual) {
            errores["cantidad"] = "No hay suficiente stock disponible"
        }

        return errores
    }

    fun validarVenta(
        productoSeleccionado: Boolean,
        cantidad: String,
        stockActual: Int?
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()

        if (!productoSeleccionado) {
            errores["producto"] = "Selecciona un producto"
        }

        val unidades = cantidad.toIntOrNull()

        if (unidades == null || unidades <= 0) {
            errores["cantidad"] = "Ingresa una cantidad mayor que cero"
        } else if (stockActual != null && unidades > stockActual) {
            errores["cantidad"] = "No hay suficiente stock disponible"
        }

        return errores
    }

    fun calcularStock(stockActual: Int, cantidad: Int, esEntrada: Boolean): Int? {
        val tipo = if (esEntrada) "ENTRADA" else "SALIDA"
        return calcularStock(stockActual, cantidad, tipo)
    }

    fun calcularStock(stockActual: Int, cantidad: Int, tipo: String): Int? {
        return try {
            val operacion: OperacionInventario = FabricaOperacionInventario.crear(tipo, cantidad)
            operacion.calcularNuevoStock(stockActual)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}