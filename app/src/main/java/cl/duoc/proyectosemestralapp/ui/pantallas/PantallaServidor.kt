package cl.duoc.proyectosemestralapp.ui.pantallas

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.duoc.proyectosemestralapp.ui.viewmodel.AutenticacionViewModel
import cl.duoc.proyectosemestralapp.ui.viewmodel.CatalogoViewModel
import cl.duoc.proyectosemestralapp.ui.viewmodel.SesionUsuario
import cl.duoc.proyectosemestralapp.ui.viewmodel.ServidorViewModel

@Composable
fun PantallaServidor(
    modeloVista: ServidorViewModel,
    modeloCatalogo: CatalogoViewModel,
    sesion: SesionUsuario,
    modeloAutenticacion: AutenticacionViewModel
) {
    val cargando by modeloVista.cargando.collectAsState()
    val productos by modeloVista.productos.collectAsState()
    val mensaje by modeloVista.mensaje.collectAsState()
    val contexto = LocalContext.current
    val rol = sesion.rol
    val puedeInventario = rol == "ADMINISTRADOR" || rol == "ENCARGADO_INVENTARIO"
    val puedeVender = rol == "ADMINISTRADOR" || rol == "VENDEDOR"
    val puedeVerVentas = puedeVender || rol == "ENCARGADO_INVENTARIO"
    val puedeVerMovimientos = puedeInventario
    var seccion by remember(rol) {
        mutableStateOf(if (rol == "VENDEDOR") "ventas" else "productos")
    }
    var verPerfil by remember { mutableStateOf(false) }

    LaunchedEffect(rol) {
        modeloVista.cargarDatos()
    }

    if (verPerfil) {
        PantallaPerfil(modeloAutenticacion, sesion) { verPerfil = false }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        Text("Kaiju - Gestión de inventario", style = MaterialTheme.typography.titleLarge)
        Text("${sesion.nombre} · ${sesion.rol}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { verPerfil = true }) { Text("Mi perfil") }
            OutlinedButton(onClick = { modeloAutenticacion.cerrarSesion() }) { Text("Cerrar sesión") }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { modeloVista.cargarDatos() },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Actualizar inventario") }
        OutlinedButton(
            onClick = {
                val detalle = productos.joinToString("\n") { producto ->
                    "${producto.nombre} - Código: ${producto.codigo}, Stock: ${producto.stock}, Precio: \$${producto.precio}"
                }
                val mensajeCompartir = "Inventario Kaiju\nProductos: ${productos.size}\n\n$detalle"
                val intento = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, mensajeCompartir)
                }
                contexto.startActivity(Intent.createChooser(intento, "Compartir inventario"))
            },
            enabled = productos.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Compartir inventario") }
        if (cargando) CircularProgressIndicator()
        androidx.compose.animation.AnimatedVisibility(visible = mensaje.isNotBlank()) {
            Text(mensaje, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Button(onClick = { seccion = "productos" }) { Text("Productos") }
            if (puedeVerMovimientos) Button(onClick = { seccion = "movimientos" }) { Text("Movimientos") }
            if (puedeVerVentas) Button(onClick = { seccion = "ventas" }) { Text("Ventas") }
            Button(onClick = { seccion = "catalogo" }) { Text("Catálogo externo") }
            if (rol == "ADMINISTRADOR") Button(onClick = { seccion = "usuarios" }) { Text("Usuarios") }
        }
        Spacer(Modifier.height(12.dp))
        AnimatedContent(
            targetState = seccion,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "transicion_secciones"
        ) { seleccion ->
            Column(modifier = Modifier.fillMaxWidth()) {
                when (seleccion) {
                    "productos" -> PantallaProductosServidor(modeloVista, cargando, puedeInventario)
                    "movimientos" -> if (puedeVerMovimientos) PantallaMovimientosServidor(modeloVista, cargando)
                    "ventas" -> if (puedeVerVentas) PantallaVentasServidor(modeloVista, cargando, puedeVender, rol != "VENDEDOR")
                    "catalogo" -> PantallaCatalogo(modeloCatalogo)
                    "usuarios" -> if (rol == "ADMINISTRADOR") PantallaUsuarios(modeloAutenticacion)
                }
            }
        }
    }
}
