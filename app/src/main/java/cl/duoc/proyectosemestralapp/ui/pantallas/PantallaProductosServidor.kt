
package cl.duoc.proyectosemestralapp.ui.pantallas

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.duoc.proyectosemestralapp.data.remoto.ProductoRemoto
import cl.duoc.proyectosemestralapp.dominio.DatosProducto
import cl.duoc.proyectosemestralapp.dominio.ReglasInventario
import cl.duoc.proyectosemestralapp.ui.viewmodel.ServidorViewModel

@Composable
fun PantallaProductosServidor(modeloVista: ServidorViewModel, cargando: Boolean, puedeGestionar: Boolean = true) {
    val productos by modeloVista.productos.collectAsState()
    val contexto = LocalContext.current
    var editando by remember { mutableStateOf<ProductoRemoto?>(null) }
    var porEliminar by remember { mutableStateOf<ProductoRemoto?>(null) }
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var stockMinimo by remember { mutableStateOf("") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    fun limpiarFormulario() {
        editando = null
        codigo = ""
        nombre = ""
        descripcion = ""
        categoria = ""
        precio = ""
        stock = ""
        stockMinimo = ""
        errores = emptyMap()
    }

    if (puedeGestionar) {
        Text(
            if (editando == null) "Nuevo producto" else "Editar producto",
            style = MaterialTheme.typography.titleMedium
        )

        CampoServidor(
            codigo,
            { codigo = it; errores = errores - "codigo" },
            "Código",
            error = errores["codigo"]
        )

        CampoServidor(
            nombre,
            { nombre = it; errores = errores - "nombre" },
            "Nombre",
            error = errores["nombre"]
        )

        CampoServidor(
            descripcion,
            { descripcion = it },
            "Descripción"
        )

        CampoServidor(
            categoria,
            { categoria = it; errores = errores - "categoria" },
            "Categoría",
            error = errores["categoria"]
        )

        CampoServidor(
            precio,
            { precio = it.filter(Char::isDigit); errores = errores - "precio" },
            "Precio",
            error = errores["precio"]
        )

        CampoServidor(
            stock,
            { stock = it.filter(Char::isDigit); errores = errores - "stock" },
            "Stock inicial",
            soloLectura = editando != null,
            error = errores["stock"]
        )

        CampoServidor(
            stockMinimo,
            { stockMinimo = it.filter(Char::isDigit); errores = errores - "stockMinimo" },
            "Stock mínimo",
            error = errores["stockMinimo"]
        )

        if (editando != null) {
            Text("Para cambiar el stock utiliza Movimientos o Ventas")
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val datos = DatosProducto(
                    codigo,
                    nombre,
                    descripcion,
                    categoria,
                    precio,
                    stock,
                    stockMinimo
                )

                val erroresEncontrados = ReglasInventario.validarProductoPorCampo(datos)

                if (erroresEncontrados.isNotEmpty()) {
                    errores = erroresEncontrados
                } else {
                    errores = emptyMap()

                    modeloVista.guardarProducto(datos, editando?.id) {
                        limpiarFormulario()

                        val vibrador = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val administrador = contexto.getSystemService(
                                Context.VIBRATOR_MANAGER_SERVICE
                            ) as VibratorManager
                            administrador.defaultVibrator
                        } else {
                            contexto.getSystemService(
                                Context.VIBRATOR_SERVICE
                            ) as Vibrator
                        }

                        if (vibrador.hasVibrator()) {
                            vibrador.vibrate(
                                VibrationEffect.createOneShot(
                                    100,
                                    VibrationEffect.DEFAULT_AMPLITUDE
                                )
                            )
                        }
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editando == null) "Registrar en Spring Boot" else "Guardar cambios")
        }

        if (editando != null) {
            OutlinedButton(
                onClick = { limpiarFormulario() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar edición")
            }
        }

    }

    Spacer(Modifier.height(16.dp))

    Text(
        "Productos del servidor (${productos.size})",
        style = MaterialTheme.typography.titleMedium
    )

    if (productos.isEmpty()) {
        Text("Todavía no hay productos en el servidor")
    }

    productos.forEach { producto ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Código: ${producto.codigo} | Categoría: ${producto.categoria}")
                Text("Precio: \$${producto.precio} | Stock: ${producto.stock}")

                if (producto.stock <= producto.stockMinimo) {
                    Text("REPONER", color = MaterialTheme.colorScheme.error)
                }

                if (puedeGestionar) {
                    OutlinedButton(
                        onClick = {
                            editando = producto
                            codigo = producto.codigo
                            nombre = producto.nombre
                            descripcion = producto.descripcion
                            categoria = producto.categoria
                            precio = producto.precio.toString()
                            stock = producto.stock.toString()
                            stockMinimo = producto.stockMinimo.toString()
                            errores = emptyMap()
                        },
                        enabled = !cargando
                    ) { Text("Editar") }

                    OutlinedButton(
                        onClick = { porEliminar = producto },
                        enabled = !cargando
                    ) { Text("Eliminar") }
                }
            }
        }
    }

    val seleccionado = porEliminar

    if (seleccionado != null) {
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Eliminar ${seleccionado.nombre} del servidor?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        modeloVista.eliminarProducto(seleccionado.id)
                        porEliminar = null

                        if (editando?.id == seleccionado.id) {
                            limpiarFormulario()
                        }
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun CampoServidor(
    valor: String,
    alCambiar: (String) -> Unit,
    titulo: String,
    soloLectura: Boolean = false,
    error: String? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(titulo) },
        readOnly = soloLectura,
        isError = !error.isNullOrBlank(),
        trailingIcon = {
            if (!error.isNullOrBlank()) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Campo con error",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        supportingText = {
            if (!error.isNullOrBlank()) {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(6.dp))
}
