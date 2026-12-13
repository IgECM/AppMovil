package cl.duoc.proyectosemestralapp

import cl.duoc.proyectosemestralapp.dominio.DatosProducto
import cl.duoc.proyectosemestralapp.dominio.ReglasInventario
import org.junit.Assert.*
import org.junit.Test

class ReglasInventarioTest {
    private fun formulario() = DatosProducto("KA-001", "Producto prueba", "", "Insumos", "100", "10", "2")

    @Test fun formularioCorrecto() = assertNull(ReglasInventario.validarProducto(formulario()))
    @Test fun codigoObligatorio() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(codigo = " ")))
    @Test fun nombreObligatorio() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(nombre = "")))
    @Test fun categoriaObligatoria() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(categoria = "")))
    @Test fun precioNegativo() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(precio = "-1")))
    @Test fun precioNoNumerico() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(precio = "abc")))
    @Test fun stockMinimoInvalido() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(stockMinimo = "abc")))
    @Test fun entradaCorrecta() = assertEquals(15, ReglasInventario.calcularStock(10, 5, true))
    @Test fun salidaCorrecta() = assertEquals(5, ReglasInventario.calcularStock(10, 5, false))
    @Test fun salidaSinStock() = assertNull(ReglasInventario.calcularStock(3, 5, false))
    @Test fun cantidadCero() = assertNull(ReglasInventario.calcularStock(10, 0, true))
    @Test fun stockNegativo() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(stock = "-1")))
    @Test fun stockNoNumerico() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(stock = "texto")))
    @Test fun stockMinimoNegativo() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(stockMinimo = "-1")))
    @Test fun precioVacio() = assertNotNull(ReglasInventario.validarProducto(formulario().copy(precio = "")))
    @Test fun stockActualNegativo() = assertNull(ReglasInventario.calcularStock(-1, 1, true))
    @Test fun salidaExacta() = assertEquals(0, ReglasInventario.calcularStock(3, 3, false))
    @Test fun cantidadNegativa() = assertNull(ReglasInventario.calcularStock(10, -1, true))
    @Test fun entradaDesbordada() = assertNull(ReglasInventario.calcularStock(Int.MAX_VALUE, 1, true))
    @Test fun devuelveErroresSeparadosPorCampo() {
        val errores = ReglasInventario.validarProductoPorCampo(
            formulario().copy(
                codigo = "",
                nombre = "",
                precio = "",
                stock = "abc"
            )
        )

        assertEquals("El código es obligatorio", errores["codigo"])
        assertEquals("El nombre es obligatorio", errores["nombre"])
        assertNotNull(errores["precio"])
        assertNotNull(errores["stock"])
        assertNull(errores["categoria"])
    }
    @Test fun productoCorrectoNoTieneErroresPorCampo() {
        val errores = ReglasInventario.validarProductoPorCampo(formulario())

        assertTrue(errores.isEmpty())
    }
    @Test fun movimientoSinProducto() {
        val errores = ReglasInventario.validarMovimiento(
            false, "5", null, "ENTRADA"
        )
        assertEquals("Selecciona un producto", errores["producto"])
    }
    @Test fun movimientoConCantidadCero() {
        val errores = ReglasInventario.validarMovimiento(
            true, "0", 10, "ENTRADA"
        )
        assertNotNull(errores["cantidad"])
    }
    @Test fun movimientoSalidaMayorAlStock() {
        val errores = ReglasInventario.validarMovimiento(
            true, "15", 10, "SALIDA"
        )
        assertEquals("No hay suficiente stock disponible", errores["cantidad"])
    }
    @Test fun movimientoEntradaMayorAlStockActual() {
        val errores = ReglasInventario.validarMovimiento(
            true, "15", 10, "ENTRADA"
        )
        assertTrue(errores.isEmpty())
    }
    @Test fun ventaSinProducto() {
        val errores = ReglasInventario.validarVenta(false, "2", null)
        assertEquals("Selecciona un producto", errores["producto"])
    }
    @Test fun ventaConCantidadCero() {
        val errores = ReglasInventario.validarVenta(true, "0", 10)
        assertNotNull(errores["cantidad"])
    }
    @Test fun ventaMayorAlStock() {
        val errores = ReglasInventario.validarVenta(true, "15", 10)
        assertEquals("No hay suficiente stock disponible", errores["cantidad"])
    }
    @Test fun ventaCorrecta() {
        val errores = ReglasInventario.validarVenta(true, "5", 10)
        assertTrue(errores.isEmpty())
    }

    @Test fun ventaPolimorficaDescuentaStock() {
        assertEquals(6, ReglasInventario.calcularStock(10, 4, "VENTA"))
    }

    @Test fun tipoMovimientoInvalidoSeManejaComoError() {
        assertNull(ReglasInventario.calcularStock(10, 2, "AJUSTE_DESCONOCIDO"))
    }

    @Test fun ventaSinStockSuficienteEsRechazada() {
        assertNull(ReglasInventario.calcularStock(3, 5, "VENTA"))
    }

}
