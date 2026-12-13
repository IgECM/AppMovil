package cl.duoc.proyectosemestralapp.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.proyectosemestralapp.ui.viewmodel.AutenticacionViewModel
import cl.duoc.proyectosemestralapp.ui.viewmodel.SesionUsuario

@Composable
fun PantallaPerfil(modelo: AutenticacionViewModel, sesion: SesionUsuario, volver: () -> Unit) {
    var nombre by remember(sesion.nombre) { mutableStateOf(sesion.nombre) }
    var telefono by remember(sesion.telefono) { mutableStateOf(sesion.telefono) }
    val mensaje by modelo.mensaje.collectAsState()
    val cargando by modelo.cargando.collectAsState()
    Column(Modifier.padding(16.dp)) {
        Text("Mi perfil", style = MaterialTheme.typography.titleLarge)
        Text("Correo: ${sesion.email}")
        Text("Rol: ${sesion.rol}")
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button(onClick = { modelo.actualizarPerfil(nombre, telefono) }, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
            Text("Guardar perfil")
        }
        Text(mensaje)
        OutlinedButton(onClick = volver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}
