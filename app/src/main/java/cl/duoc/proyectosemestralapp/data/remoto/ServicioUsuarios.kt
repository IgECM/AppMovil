package cl.duoc.proyectosemestralapp.data.remoto

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServicioUsuarios {
    @POST("api/auth/login")
    suspend fun iniciarSesion(@Body datos: LoginPeticion): AuthRemota

    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroPeticion): AuthRemota

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperacionPeticion): RecuperacionRemota

    @POST("api/auth/restablecer")
    suspend fun restablecer(@Body datos: RestablecerPasswordPeticion)

    @GET("api/usuarios/perfil")
    suspend fun perfil(): PerfilRemoto

    @PUT("api/usuarios/perfil")
    suspend fun actualizarPerfil(@Body datos: PerfilActualizacionPeticion): PerfilRemoto

    @GET("api/usuarios")
    suspend fun listarUsuarios(): List<PerfilRemoto>

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body datos: UsuarioCrearPeticion): PerfilRemoto

    @PUT("api/usuarios/{id}")
    suspend fun editarUsuario(@Path("id") id: Long, @Body datos: UsuarioEditarPeticion): PerfilRemoto
}
