
package cl.duoc.proyectosemestralapp.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.proyectosemestralapp.dominio.ReglasInventario
import cl.duoc.proyectosemestralapp.ui.viewmodel.ServidorViewModel

@Composable
fun PantallaVentasServidor(modeloVista: ServidorViewModel, cargando: Boolean, puedeRegistrar: Boolean = true, mostrarIndicadores: Boolean = true) {
    val productos by modeloVista.productos.collectAsState()
    val ventas by modeloVista.ventas.collectAsState()

    var idSeleccionado by remember { mutableStateOf<Long?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    if (puedeRegistrar) {
        Text("Registrar venta", style = MaterialTheme.typography.titleMedium)
        Text("Selecciona el producto")

        productos.forEach { producto ->
            Row(modifier = Modifier.fillMaxWidth()) {
                RadioButton(
                    selected = idSeleccionado == producto.id,
                    onClick = {
                        idSeleccionado = producto.id
                        errores = errores - "producto" - "cantidad"
                    }
                )

                Column {
                    Text(producto.nombre)
                    Text("Stock: ${producto.stock} | Precio: \$${producto.precio}")
                }
            }
        }

        if (errores.containsKey("producto")) {
            Row {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Error",
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    errores["producto"] ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        OutlinedTextField(
            value = cantidad,
            onValueChange = {
                cantidad = it.filter(Char::isDigit)
                errores = errores - "cantidad"
            },
            label = { Text("Unidades vendidas") },
            isError = errores.containsKey("cantidad"),
            trailingIcon = {
                if (errores.containsKey("cantidad")) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Campo con error",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            supportingText = {
                errores["cantidad"]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val producto = productos.find { it.id == idSeleccionado }

                val erroresEncontrados = ReglasInventario.validarVenta(
                    productoSeleccionado = producto != null,
                    cantidad = cantidad,
                    stockActual = producto?.stock
                )

                if (erroresEncontrados.isNotEmpty()) {
                    errores = erroresEncontrados
                } else {
                    val id = producto!!.id
                    val unidades = cantidad.toInt()

                    modeloVista.registrarVenta(id, unidades) {
                        cantidad = ""
                        errores = emptyMap()
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar venta en Spring Boot")
        }

    }

    Spacer(Modifier.height(16.dp))

    Text("Ventas del servidor", style = MaterialTheme.typography.titleMedium)

    if (mostrarIndicadores && ventas.isNotEmpty()) {
        val cantidadesPorProducto = ventas.groupBy { it.productoId }
            .mapValues { (_, registros) -> registros.sumOf { it.cantidad } }
        val masVendido = productos.maxByOrNull { cantidadesPorProducto[it.id] ?: 0 }
        val menosVendido = productos.minByOrNull { cantidadesPorProducto[it.id] ?: 0 }
        val ventasPorPeriodo = ventas.groupBy { it.fechaRegistro.take(7) }
            .mapValues { (_, registros) -> registros.sumOf { it.total } }
            .toSortedMap()
        val ventasPorCategoria = ventas.groupBy { venta ->
            productos.firstOrNull { it.id == venta.productoId }?.categoria ?: "Sin categoría"
        }.mapValues { (_, registros) -> registros.sumOf { it.total } }.toSortedMap()

        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Column(Modifier.padding(12.dp)) {
                Text("Indicadores comerciales", style = MaterialTheme.typography.titleSmall)
                Text("Producto más vendido: ${masVendido?.nombre ?: "No disponible"}")
                Text("Unidades: ${masVendido?.let { cantidadesPorProducto[it.id] ?: 0 } ?: 0}")
                Text("Producto menos vendido: ${menosVendido?.nombre ?: "No disponible"}")
                Text("Unidades: ${menosVendido?.let { cantidadesPorProducto[it.id] ?: 0 } ?: 0}")
                Text("Ventas por período:")
                ventasPorPeriodo.forEach { (periodo, total) ->
                    Text("$periodo: \$${total}")
                }
                Text("Ventas por categoría:")
                ventasPorCategoria.forEach { (categoria, total) ->
                    Text("$categoria: \$${total}")
                }
            }
        }
    }

    if (ventas.isEmpty()) {
        Text("Todavía no hay ventas")
    }

    ventas.take(15).forEach { venta ->
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Column(Modifier.padding(10.dp)) {
                Text("Producto: ${venta.codigoProducto}")
                Text("Cantidad: ${venta.cantidad}")
                Text("Total: \$${venta.total}")
                Text(venta.fechaRegistro.take(19).replace("T", " ") + " UTC")
            }
        }
    }
}
