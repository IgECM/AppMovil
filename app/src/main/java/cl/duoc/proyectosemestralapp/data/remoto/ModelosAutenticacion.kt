package cl.duoc.proyectosemestralapp.data.remoto

data class LoginPeticion(
    val email: String,
    val password: String
)

data class RegistroPeticion(
    val nombre: String,
    val email: String,
    val password: String,
    val telefono: String
)

data class AuthRemota(
    val token: String,
    val tipo: String,
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String
)

data class PerfilRemoto(
    val id: Long,
    val nombre: String,
    val email: String,
    val telefono: String?,
    val rol: String
)

data class PerfilActualizacionPeticion(
    val nombre: String,
    val telefono: String
)

data class RecuperacionPeticion(
    val email: String
)

data class RecuperacionRemota(
    val mensaje: String,
    val tokenDesarrollo: String?
)

data class RestablecerPasswordPeticion(
    val token: String,
    val password: String
)

data class UsuarioCrearPeticion(
    val nombre: String,
    val email: String,
    val password: String,
    val telefono: String,
    val rol: String
)

data class UsuarioEditarPeticion(
    val nombre: String,
    val email: String,
    val telefono: String,
    val rol: String,
    val password: String? = null
)
