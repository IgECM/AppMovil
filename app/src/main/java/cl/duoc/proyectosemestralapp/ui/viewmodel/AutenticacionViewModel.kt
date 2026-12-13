package cl.duoc.proyectosemestralapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.proyectosemestralapp.data.remoto.PerfilRemoto
import cl.duoc.proyectosemestralapp.data.remoto.RecuperacionRemota
import cl.duoc.proyectosemestralapp.data.repositorio.AutenticacionRepositorio
import cl.duoc.proyectosemestralapp.seguridad.AlmacenSesion
import cl.duoc.proyectosemestralapp.seguridad.SesionStorage
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class SesionUsuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String,
    val telefono: String = ""
)

class AutenticacionViewModel(
    private val repositorio: AutenticacionRepositorio = AutenticacionRepositorio(),
    private val almacenSesion: SesionStorage = AlmacenSesion
) : ViewModel() {
    private val _sesion = MutableStateFlow<SesionUsuario?>(null)
    val sesion = _sesion.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()

    private val _mensaje = MutableStateFlow("")
    val mensaje = _mensaje.asStateFlow()

    private val _recuperacion = MutableStateFlow<RecuperacionRemota?>(null)
    val recuperacion = _recuperacion.asStateFlow()

    private val _usuarios = MutableStateFlow<List<PerfilRemoto>>(emptyList())
    val usuarios = _usuarios.asStateFlow()

    fun cargarSesionGuardada() {
        val token = almacenSesion.obtenerToken()
        if (token.isNullOrBlank()) return
        _sesion.value = SesionUsuario(
            almacenSesion.obtenerId(),
            almacenSesion.obtenerNombre(),
            almacenSesion.obtenerEmail(),
            almacenSesion.obtenerRol(),
            almacenSesion.obtenerTelefono()
        )
        viewModelScope.launch {
            try {
                val perfil = repositorio.perfil()
                guardarPerfil(perfil)
            } catch (excepcion: HttpException) {
                if (excepcion.code() == 401 || excepcion.code() == 403) {
                    cerrarSesion()
                } else {
                    _mensaje.value =
                        "No se pudo validar la sesión. Se conserva la información local."
                }
            } catch (_: IOException) {
                _mensaje.value =
                    "Sin conexión. Se conserva la sesión para consultar los últimos datos guardados."
            } catch (_: Exception) {
                _mensaje.value = "No se pudo actualizar el perfil. Se conserva la sesión local."
            }
        }
    }

    fun iniciarSesion(email: String, password: String) {
        if (email.isBlank() || !email.contains("@") || password.isBlank()) {
            _mensaje.value = "Ingresa un correo válido y una contraseña."
            return
        }
        ejecutar {
            val respuesta = repositorio.iniciarSesion(email, password)
            almacenSesion.guardar(
                respuesta.token,
                respuesta.id,
                respuesta.nombre,
                respuesta.email,
                respuesta.rol
            )
            _sesion.value =
                SesionUsuario(respuesta.id, respuesta.nombre, respuesta.email, respuesta.rol)
            guardarPerfil(repositorio.perfil())
            _mensaje.value = "Sesión iniciada."
        }
    }

    fun registrar(nombre: String, email: String, password: String, telefono: String) {
        if (nombre.isBlank() || email.isBlank() || !email.contains("@") || password.length < 8) {
            _mensaje.value = "Revisa el nombre, correo y contraseña (mínimo 8 caracteres)."
            return
        }
        ejecutar {
            val respuesta = repositorio.registrar(nombre, email, password, telefono)
            almacenSesion.guardar(
                respuesta.token,
                respuesta.id,
                respuesta.nombre,
                respuesta.email,
                respuesta.rol
            )
            _sesion.value =
                SesionUsuario(respuesta.id, respuesta.nombre, respuesta.email, respuesta.rol)
            guardarPerfil(repositorio.perfil())
            _mensaje.value = "Cuenta creada correctamente."
        }
    }

    fun solicitarRecuperacion(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            _mensaje.value = "Ingresa un correo válido."
            return
        }
        _recuperacion.value = null
        ejecutar {
            _recuperacion.value = repositorio.recuperar(email)
            _mensaje.value = _recuperacion.value?.mensaje.orEmpty()
        }
    }

    fun restablecerPassword(token: String, password: String) {
        if (token.isBlank() || password.length < 8) {
            _mensaje.value = "Ingresa el código y una contraseña de al menos 8 caracteres."
            return
        }
        ejecutar {
            repositorio.restablecer(token, password)
            _recuperacion.value = null
            _mensaje.value = "Contraseña actualizada. Ya puedes iniciar sesión."
        }
    }

    fun actualizarPerfil(nombre: String, telefono: String) {
        if (nombre.isBlank()) {
            _mensaje.value = "El nombre no puede estar vacío."
            return
        }
        ejecutar {
            val perfil = repositorio.actualizarPerfil(nombre, telefono)
            guardarPerfil(perfil)
            _mensaje.value = "Perfil actualizado."
        }
    }

    fun cargarUsuarios() {
        ejecutar { _usuarios.value = repositorio.listarUsuarios() }
    }

    fun crearUsuario(
        nombre: String,
        email: String,
        password: String,
        telefono: String,
        rol: String
    ) {
        if (nombre.isBlank() || email.isBlank() || !email.contains("@") || password.length < 8) {
            _mensaje.value = "Completa los campos y usa una contraseña de al menos 8 caracteres."
            return
        }
        ejecutar {
            repositorio.crearUsuario(nombre, email, password, telefono, rol)
            _usuarios.value = repositorio.listarUsuarios()
            _mensaje.value = "Usuario creado correctamente."
        }
    }

    fun editarUsuario(
        id: Long,
        nombre: String,
        email: String,
        telefono: String,
        rol: String,
        password: String,
        alExito: () -> Unit = {}
    ) {
        if (nombre.isBlank() || email.isBlank() || !email.contains("@")) {
            _mensaje.value = "Completa el nombre y un correo válido."
            return
        }
        if (password.isNotBlank() && password.length < 8) {
            _mensaje.value = "La nueva contraseña debe tener al menos 8 caracteres."
            return
        }
        ejecutar {
            val actualizado = repositorio.editarUsuario(id, nombre, email, telefono, rol, password)
            _usuarios.value = repositorio.listarUsuarios()
            if (actualizado.id == _sesion.value?.id) {
                guardarPerfil(actualizado)
            }
            _mensaje.value = "Usuario actualizado correctamente."
            alExito()
        }
    }

    fun cerrarSesion() {
        almacenSesion.limpiar()
        _sesion.value = null
        _mensaje.value = "Sesión cerrada."
        _usuarios.value = emptyList()
    }

    private fun guardarPerfil(perfil: PerfilRemoto) {
        val token = almacenSesion.obtenerToken() ?: return
        almacenSesion.guardar(
            token,
            perfil.id,
            perfil.nombre,
            perfil.email,
            perfil.rol,
            perfil.telefono.orEmpty()
        )
        _sesion.value = SesionUsuario(
            perfil.id,
            perfil.nombre,
            perfil.email,
            perfil.rol,
            perfil.telefono.orEmpty()
        )
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        if (_cargando.value) return
        viewModelScope.launch {
            _cargando.value = true
            _mensaje.value = ""
            try {
                accion()
            } catch (excepcion: HttpException) {
                _mensaje.value = when (excepcion.code()) {
                    400 -> "Los datos enviados no son válidos o el código venció."
                    401 -> "Credenciales incorrectas o sesión vencida."
                    403 -> "Tu rol no tiene permiso para realizar esta acción."
                    404 -> "No se encontró la información solicitada."
                    409 -> "El correo ya está registrado."
                    else -> "Error del servidor: ${excepcion.code()}"
                }
            } catch (excepcion: IOException) {
                _mensaje.value = "No hay conexión con el servidor Kaiju."
            } catch (_: Exception) {
                _mensaje.value = "No se pudo completar la operación."
            } finally {
                _cargando.value = false
            }
        }
    }
}