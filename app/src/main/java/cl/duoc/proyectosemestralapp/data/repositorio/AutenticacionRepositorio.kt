package cl.duoc.proyectosemestralapp.data.repositorio

import cl.duoc.proyectosemestralapp.data.remoto.AuthRemota
import cl.duoc.proyectosemestralapp.data.remoto.ConfiguracionServidor
import cl.duoc.proyectosemestralapp.data.remoto.LoginPeticion
import cl.duoc.proyectosemestralapp.data.remoto.PerfilActualizacionPeticion
import cl.duoc.proyectosemestralapp.data.remoto.PerfilRemoto
import cl.duoc.proyectosemestralapp.data.remoto.RecuperacionPeticion
import cl.duoc.proyectosemestralapp.data.remoto.RecuperacionRemota
import cl.duoc.proyectosemestralapp.data.remoto.RegistroPeticion
import cl.duoc.proyectosemestralapp.data.remoto.RestablecerPasswordPeticion
import cl.duoc.proyectosemestralapp.data.remoto.UsuarioCrearPeticion
import cl.duoc.proyectosemestralapp.data.remoto.UsuarioEditarPeticion
import cl.duoc.proyectosemestralapp.data.remoto.ServicioUsuarios

class AutenticacionRepositorio(
    private val servicio: ServicioUsuarios = ConfiguracionServidor.usuarios
) {

    suspend fun iniciarSesion(email: String, password: String): AuthRemota =
        servicio.iniciarSesion(LoginPeticion(email.trim(), password))

    suspend fun registrar(nombre: String, email: String, password: String, telefono: String): AuthRemota =
        servicio.registrar(RegistroPeticion(nombre.trim(), email.trim(), password, telefono.trim()))

    suspend fun recuperar(email: String): RecuperacionRemota =
        servicio.recuperar(RecuperacionPeticion(email.trim()))

    suspend fun restablecer(token: String, password: String) =
        servicio.restablecer(RestablecerPasswordPeticion(token.trim(), password))

    suspend fun perfil(): PerfilRemoto = servicio.perfil()

    suspend fun actualizarPerfil(nombre: String, telefono: String): PerfilRemoto =
        servicio.actualizarPerfil(PerfilActualizacionPeticion(nombre.trim(), telefono.trim()))

    suspend fun listarUsuarios(): List<PerfilRemoto> = servicio.listarUsuarios()

    suspend fun crearUsuario(
        nombre: String,
        email: String,
        password: String,
        telefono: String,
        rol: String
    ): PerfilRemoto = servicio.crearUsuario(
        UsuarioCrearPeticion(nombre.trim(), email.trim(), password, telefono.trim(), rol)
    )

    suspend fun editarUsuario(
        id: Long,
        nombre: String,
        email: String,
        telefono: String,
        rol: String,
        password: String
    ): PerfilRemoto = servicio.editarUsuario(
        id,
        UsuarioEditarPeticion(
            nombre.trim(),
            email.trim(),
            telefono.trim(),
            rol,
            password.ifBlank { null }
        )
    )
}