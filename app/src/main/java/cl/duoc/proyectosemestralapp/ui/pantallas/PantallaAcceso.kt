package cl.duoc.proyectosemestralapp.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cl.duoc.proyectosemestralapp.R
import cl.duoc.proyectosemestralapp.ui.viewmodel.AutenticacionViewModel

@Composable
fun PantallaAcceso(modelo: AutenticacionViewModel) {
    var modo by remember { mutableStateOf("login") }
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    val cargando by modelo.cargando.collectAsState()
    val mensaje by modelo.mensaje.collectAsState()
    val recuperacionEstado by modelo.recuperacion.collectAsState()
    val recuperacion = recuperacionEstado

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_kaiju),
            contentDescription = "Logo de Kaiju",
            modifier = Modifier.size(72.dp)
        )
        Text("KAIJU", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text("Gestión y trazabilidad de inventario", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(24.dp))

        when (modo) {
            "login" -> {
                Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
                CampoAcceso(email, { email = it }, "Correo electrónico")
                CampoAcceso(password, { password = it }, "Contraseña", true)
                Button(
                    onClick = { modelo.iniciarSesion(email, password) },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ingresar") }
                OutlinedButton(onClick = { modo = "registro" }, modifier = Modifier.fillMaxWidth()) { Text("Crear cuenta") }
                OutlinedButton(onClick = { modo = "recuperar" }, modifier = Modifier.fillMaxWidth()) { Text("Olvidé mi contraseña") }
            }
            "registro" -> {
                Text("Crear cuenta", style = MaterialTheme.typography.titleLarge)
                CampoAcceso(nombre, { nombre = it }, "Nombre")
                CampoAcceso(email, { email = it }, "Correo electrónico")
                CampoAcceso(telefono, { telefono = it }, "Teléfono")
                CampoAcceso(password, { password = it }, "Contraseña (mínimo 8 caracteres)", true)
                Text("Las cuentas nuevas se registran con el rol CLIENTE.", style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = { modelo.registrar(nombre, email, password, telefono) },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Registrarme") }
                OutlinedButton(onClick = { modo = "login" }, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
            }
            "recuperar" -> {
                Text("Recuperar contraseña", style = MaterialTheme.typography.titleLarge)
                CampoAcceso(email, { email = it }, "Correo electrónico")

                Button(
                    onClick = { modelo.solicitarRecuperacion(email) },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Solicitar código")
                }

                val resultadoRecuperacion = recuperacion

                if (resultadoRecuperacion != null) {
                    resultadoRecuperacion.tokenDesarrollo?.let {
                        Text(
                            "Código de prueba: $it",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    CampoAcceso(token, { token = it }, "Código de recuperación")
                    CampoAcceso(password, { password = it }, "Nueva contraseña", true)

                    Button(
                        onClick = {
                            modelo.restablecerPassword(
                                token.ifBlank { resultadoRecuperacion.tokenDesarrollo.orEmpty() },
                                password
                            )
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cambiar contraseña")
                    }
                }

                OutlinedButton(
                    onClick = { modo = "login" },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Volver")
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        AnimatedVisibility(visible = mensaje.isNotBlank()) {
            Text(mensaje, color = if (mensaje.contains("correct") || mensaje.contains("actualizada")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
        }
        if (cargando) CircularProgressIndicator()
    }
}

@Composable
private fun CampoAcceso(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    esPassword: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        visualTransformation = if (esPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}
