package cl.duoc.proyectosemestralapp.data.repositorio

import androidx.room.withTransaction
import cl.duoc.proyectosemestralapp.data.local.AppDatabase
import cl.duoc.proyectosemestralapp.data.local.MovimientoEntity
import cl.duoc.proyectosemestralapp.data.local.ProductoEntity
import cl.duoc.proyectosemestralapp.data.local.VentaEntity
import cl.duoc.proyectosemestralapp.data.remoto.MovimientoRemoto
import cl.duoc.proyectosemestralapp.data.remoto.ProductoRemoto
import cl.duoc.proyectosemestralapp.data.remoto.VentaRemota
import cl.duoc.proyectosemestralapp.seguridad.AlmacenSesion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SincronizacionRepositorio(
    private val baseDatos: AppDatabase,
    private val repositorioRemoto: ServidorRepositorio = ServidorRepositorio(),
    private val obtenerRolActual: () -> String = { AlmacenSesion.obtenerRol() }
) {

    private val productosDao = baseDatos.productoDao()
    private val movimientosDao = baseDatos.movimientoDao()
    private val ventasDao = baseDatos.ventaDao()

    val productos: Flow<List<ProductoRemoto>> =
        productosDao.obtenerProductosServidor().map { lista ->
            lista.mapNotNull { producto ->
                producto.servidorId?.let { servidorId ->
                    ProductoRemoto(
                        id = servidorId,
                        codigo = producto.codigo,
                        nombre = producto.nombre,
                        descripcion = producto.descripcion,
                        categoria = producto.categoria,
                        precio = producto.precio,
                        stock = producto.stock,
                        stockMinimo = producto.stockMinimo
                    )
                }
            }
        }

    val movimientos: Flow<List<MovimientoRemoto>> =
        movimientosDao.obtenerMovimientosServidor().map { lista ->
            lista.mapNotNull { movimiento ->
                movimiento.servidorId?.let { servidorId ->
                    MovimientoRemoto(
                        id = servidorId,
                        productoId = movimiento.productoServidorId ?: 0L,
                        codigoProducto = movimiento.codigoProducto,
                        tipo = movimiento.tipo,
                        cantidad = movimiento.cantidad,
                        stockAnterior = movimiento.stockAnterior,
                        stockPosterior = movimiento.stockPosterior,
                        fechaRegistro = movimiento.fechaRegistroServidor.orEmpty()
                    )
                }
            }
        }

    val ventas: Flow<List<VentaRemota>> =
        ventasDao.obtenerVentas().map { lista ->
            lista.map { venta ->
                VentaRemota(
                    id = venta.servidorId,
                    productoId = venta.productoServidorId,
                    codigoProducto = venta.codigoProducto,
                    cantidad = venta.cantidad,
                    precioUnitario = venta.precioUnitario,
                    total = venta.total,
                    fechaRegistro = venta.fechaRegistro
                )
            }
        }

    suspend fun sincronizar() {
        val rol = obtenerRolActual()
        val puedeConsultarMovimientos = rol == "ADMINISTRADOR" || rol == "ENCARGADO_INVENTARIO"
        val puedeConsultarVentas = puedeConsultarMovimientos || rol == "VENDEDOR"

        val productosRemotos = repositorioRemoto.listarProductos()
        val movimientosRemotos = if (puedeConsultarMovimientos) {
            repositorioRemoto.listarMovimientos()
        } else {
            emptyList()
        }
        val ventasRemotas = if (puedeConsultarVentas) {
            repositorioRemoto.listarVentas()
        } else {
            emptyList()
        }

        baseDatos.withTransaction {
            productosDao.eliminarProductosServidor()
            movimientosDao.eliminarMovimientosServidor()
            ventasDao.eliminarVentas()

            if (productosRemotos.isNotEmpty()) {
                productosDao.insertarProductosServidor(
                    productosRemotos.map { producto ->
                        ProductoEntity(
                            codigo = producto.codigo,
                            nombre = producto.nombre,
                            descripcion = producto.descripcion,
                            categoria = producto.categoria,
                            precio = producto.precio,
                            stock = producto.stock,
                            stockMinimo = producto.stockMinimo,
                            servidorId = producto.id
                        )
                    }
                )
            }

            if (movimientosRemotos.isNotEmpty()) {
                movimientosDao.insertarMovimientosServidor(
                    movimientosRemotos.map { movimiento ->
                        MovimientoEntity(
                            productoId = 0,
                            codigoProducto = movimiento.codigoProducto,
                            tipo = movimiento.tipo,
                            cantidad = movimiento.cantidad,
                            stockAnterior = movimiento.stockAnterior,
                            stockPosterior = movimiento.stockPosterior,
                            fechaRegistro = 0L,
                            servidorId = movimiento.id,
                            productoServidorId = movimiento.productoId,
                            fechaRegistroServidor = movimiento.fechaRegistro
                        )
                    }
                )
            }

            if (ventasRemotas.isNotEmpty()) {
                ventasDao.insertarVentas(
                    ventasRemotas.map { venta ->
                        VentaEntity(
                            servidorId = venta.id,
                            productoServidorId = venta.productoId,
                            codigoProducto = venta.codigoProducto,
                            cantidad = venta.cantidad,
                            precioUnitario = venta.precioUnitario,
                            total = venta.total,
                            fechaRegistro = venta.fechaRegistro
                        )
                    }
                )
            }
        }
    }
}
