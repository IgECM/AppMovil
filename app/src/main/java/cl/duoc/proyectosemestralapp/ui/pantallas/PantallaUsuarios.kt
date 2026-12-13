package cl.duoc.proyectosemestralapp.ui.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import cl.duoc.proyectosemestralapp.data.remoto.PerfilRemoto
import cl.duoc.proyectosemestralapp.ui.viewmodel.AutenticacionViewModel

@Composable
fun PantallaUsuarios(modelo: AutenticacionViewModel) {
    val usuarios by modelo.usuarios.collectAsState()
    val cargando by modelo.cargando.collectAsState()
    val mensaje by modelo.mensaje.collectAsState()
    val sesion by modelo.sesion.collectAsState()
    var editando by remember { mutableStateOf<PerfilRemoto?>(null) }
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("ENCARGADO_INVENTARIO") }
    var desplegado by remember { mutableStateOf(false) }
    val roles = listOf("ADMINISTRADOR", "ENCARGADO_INVENTARIO", "VENDEDOR", "CLIENTE")
    val editandoMiCuenta = editando != null && editando?.id == sesion?.id

    fun limpiarFormulario() {
        editando = null
        nombre = ""
        email = ""
        password = ""
        telefono = ""
        rol = "ENCARGADO_INVENTARIO"
    }

    LaunchedEffect(Unit) { modelo.cargarUsuarios() }

    Column {
        Text(
            if (editando == null) "Administración de usuarios" else "Editar usuario",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            email,
            { email = it },
            label = { Text("Correo") },
            enabled = !editandoMiCuenta,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            password,
            { password = it },
            label = {
                Text(
                    if (editando == null) "Contraseña (mínimo 8)"
                    else "Nueva contraseña (opcional, mínimo 8)"
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
        Row {
            OutlinedButton(onClick = { desplegado = true }, enabled = !editandoMiCuenta) { Text(rol) }
            DropdownMenu(expanded = desplegado, onDismissRequest = { desplegado = false }) {
                roles.forEach { opcion ->
                    DropdownMenuItem(text = { Text(opcion) }, onClick = { rol = opcion; desplegado = false })
                }
            }
        }
        if (editandoMiCuenta) {
            Text(
                "En tu propia cuenta no se puede cambiar el rol ni el correo.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        androidx.compose.animation.AnimatedVisibility(visible = mensaje.isNotBlank()) {
            Text(mensaje, color = MaterialTheme.colorScheme.primary)
        }
        if (editando == null) {
            Button(
                onClick = { modelo.crearUsuario(nombre, email, password, telefono, rol) },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Crear usuario") }
        } else {
            Button(
                onClick = {
                    val usuario = editando ?: return@Button
                    modelo.editarUsuario(
                        usuario.id, nombre, email, telefono, rol, password
                    ) { limpiarFormulario() }
                },
                enabled = !cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar cambios") }
            OutlinedButton(
                onClick = { limpiarFormulario() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cancelar edicion") }
        }
        Spacer(Modifier.height(12.dp))
        Text("Usuarios registrados (${usuarios.size})", style = MaterialTheme.typography.titleMedium)
        usuarios.forEach { usuario ->
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Text(usuario.nombre)
                Text("${usuario.email} - ${usuario.rol}", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(
                    onClick = {
                        editando = usuario
                        nombre = usuario.nombre
                        email = usuario.email
                        telefono = usuario.telefono.orEmpty()
                        rol = usuario.rol
                        password = ""
                    },
                    enabled = !cargando
                ) { Text("Editar") }
            }
        }
    }
}
