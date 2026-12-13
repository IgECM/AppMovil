package cl.duoc.proyectosemestralapp

import androidx.room.Room
import cl.duoc.proyectosemestralapp.data.local.AppDatabase
import cl.duoc.proyectosemestralapp.data.local.MovimientoEntity
import cl.duoc.proyectosemestralapp.data.local.ProductoEntity
import cl.duoc.proyectosemestralapp.data.local.VentaEntity
import cl.duoc.proyectosemestralapp.data.remoto.MovimientoRemoto
import cl.duoc.proyectosemestralapp.data.remoto.ProductoRemoto
import cl.duoc.proyectosemestralapp.data.remoto.VentaRemota
import cl.duoc.proyectosemestralapp.data.repositorio.ServidorRepositorio
import cl.duoc.proyectosemestralapp.data.repositorio.SincronizacionRepositorio
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SincronizacionRepositorioTest {
    private lateinit var baseDatos: AppDatabase
    private val remoto = mockk<ServidorRepositorio>()

    @Before
    fun iniciar() {
        baseDatos = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun cerrar() {
        baseDatos.close()
    }

    private fun producto() = ProductoRemoto(
        1, "K-001", "Camisa", "Blanca", "Ropa", 5000, 8, 2
    )

    private fun movimiento() = MovimientoRemoto(
        2, 1, "K-001", "ENTRADA", 5, 3, 8, "2026-12-13T10:00:00Z"
    )

    private fun venta() = VentaRemota(
        3, 1, "K-001", 1, 5000, 5000L, "2026-12-13T10:10:00Z"
    )

    private suspend fun insertarDatosRestringidos() {
        baseDatos.movimientoDao().insertarMovimientosServidor(
            listOf(
                MovimientoEntity(
                    productoId = 0,
                    codigoProducto = "K-001",
                    tipo = "ENTRADA",
                    cantidad = 5,
                    stockAnterior = 3,
                    stockPosterior = 8,
                    fechaRegistro = 0,
                    servidorId = 2,
                    productoServidorId = 1,
                    fechaRegistroServidor = "2026-12-13T10:00:00Z"
                )
            )
        )
        baseDatos.ventaDao().insertarVentas(
            listOf(
                VentaEntity(3, 1, "K-001", 1, 5000, 5000L, "2026-12-13T10:10:00Z")
            )
        )
    }

    @Test
    fun clienteSoloSincronizaProductosYEliminaDatosNoPermitidos() = runBlocking {
        insertarDatosRestringidos()
        coEvery { remoto.listarProductos() } returns listOf(producto())

        val sincronizador = SincronizacionRepositorio(baseDatos, remoto) { "CLIENTE" }
        sincronizador.sincronizar()

        assertEquals(1, sincronizador.productos.first().size)
        assertEquals(0, sincronizador.movimientos.first().size)
        assertEquals(0, sincronizador.ventas.first().size)
        coVerify(exactly = 0) { remoto.listarMovimientos() }
        coVerify(exactly = 0) { remoto.listarVentas() }
    }

    @Test
    fun administradorSincronizaLosTresTiposDeDatos() = runBlocking {
        coEvery { remoto.listarProductos() } returns listOf(producto())
        coEvery { remoto.listarMovimientos() } returns listOf(movimiento())
        coEvery { remoto.listarVentas() } returns listOf(venta())

        val sincronizador = SincronizacionRepositorio(baseDatos, remoto) { "ADMINISTRADOR" }
        sincronizador.sincronizar()

        assertEquals(1, sincronizador.productos.first().size)
        assertEquals(1, sincronizador.movimientos.first().size)
        assertEquals(1, sincronizador.ventas.first().size)
    }

    @Test
    fun vendedorSincronizaProductosYVentasPeroNoMovimientos() = runBlocking {
        coEvery { remoto.listarProductos() } returns listOf(producto())
        coEvery { remoto.listarVentas() } returns listOf(venta())

        val sincronizador = SincronizacionRepositorio(baseDatos, remoto) { "VENDEDOR" }
        sincronizador.sincronizar()

        assertEquals(1, sincronizador.productos.first().size)
        assertEquals(0, sincronizador.movimientos.first().size)
        assertEquals(1, sincronizador.ventas.first().size)
        coVerify(exactly = 0) { remoto.listarMovimientos() }
    }
}
