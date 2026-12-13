package cl.duoc.proyectosemestralapp

import cl.duoc.proyectosemestralapp.data.remoto.AuthRemota
import cl.duoc.proyectosemestralapp.data.remoto.PerfilRemoto
import cl.duoc.proyectosemestralapp.data.remoto.RecuperacionRemota
import cl.duoc.proyectosemestralapp.data.repositorio.AutenticacionRepositorio
import cl.duoc.proyectosemestralapp.seguridad.SesionStorage
import cl.duoc.proyectosemestralapp.ui.viewmodel.AutenticacionViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import okhttp3.ResponseBody
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AutenticacionViewModelTest {
    @get:Rule val regla = ReglaDespachador()
    private val repositorio = mockk<AutenticacionRepositorio>()
    private val almacenamiento = mockk<SesionStorage>(relaxed = true)

    private fun modelo() = AutenticacionViewModel(repositorio, almacenamiento)
    private fun auth() = AuthRemota("jwt", "Bearer", 7, "Ana", "ana@kaiju.cl", "CLIENTE")
    private fun perfil() = PerfilRemoto(7, "Ana", "ana@kaiju.cl", "+56911111111", "CLIENTE")

    @Test
    fun rechazaInicioSesionIncompleto() {
        val modelo = modelo()
        modelo.iniciarSesion("", "")
        assertEquals("Ingresa un correo válido y una contraseña.", modelo.mensaje.value)
        assertFalse(modelo.cargando.value)
    }

    @Test
    fun rechazaRegistroIncompleto() {
        val modelo = modelo()
        modelo.registrar("", "correo", "123", "")
        assertTrue(modelo.mensaje.value.contains("Revisa el nombre"))
    }

    @Test
    fun rechazaCorreoDeRecuperacionInvalido() {
        val modelo = modelo()
        modelo.solicitarRecuperacion("correo")
        assertEquals("Ingresa un correo válido.", modelo.mensaje.value)
    }

    @Test
    fun rechazaRestablecimientoIncompleto() {
        val modelo = modelo()
        modelo.restablecerPassword("", "123")
        assertTrue(modelo.mensaje.value.contains("Ingresa el código"))
    }

    @Test
    fun rechazaPerfilSinNombre() {
        val modelo = modelo()
        modelo.actualizarPerfil(" ", "")
        assertEquals("El nombre no puede estar vacío.", modelo.mensaje.value)
    }

    @Test
    fun rechazaCrearUsuarioIncompleto() {
        val modelo = modelo()
        modelo.crearUsuario("Ana", "correo", "123", "", "VENDEDOR")
        assertTrue(modelo.mensaje.value.contains("Completa los campos"))
    }

    @Test
    fun iniciaSesionYGuardaPerfil() = runTest {
        every { almacenamiento.obtenerToken() } returns "jwt"
        coEvery { repositorio.iniciarSesion("ana@kaiju.cl", "clave1234") } returns auth()
        coEvery { repositorio.perfil() } returns perfil()
        val modelo = modelo()
        modelo.iniciarSesion("ana@kaiju.cl", "clave1234")
        advanceUntilIdle()
        assertEquals("Ana", modelo.sesion.value?.nombre)
        assertEquals("CLIENTE", modelo.sesion.value?.rol)
        verify { almacenamiento.guardar("jwt", 7, "Ana", "ana@kaiju.cl", "CLIENTE") }
        verify { almacenamiento.guardar("jwt", 7, "Ana", "ana@kaiju.cl", "CLIENTE", "+56911111111") }
    }

    @Test
    fun registraYAutenticaCliente() = runTest {
        every { almacenamiento.obtenerToken() } returns "jwt"
        coEvery { repositorio.registrar("Ana", "ana@kaiju.cl", "clave1234", "123") } returns auth()
        coEvery { repositorio.perfil() } returns perfil()
        val modelo = modelo()
        modelo.registrar("Ana", "ana@kaiju.cl", "clave1234", "123")
        advanceUntilIdle()
        assertEquals("CLIENTE", modelo.sesion.value?.rol)
        assertEquals("Cuenta creada correctamente.", modelo.mensaje.value)
    }

    @Test
    fun mantieneSesionGuardadaCuandoNoHayInternet() = runTest {
        every { almacenamiento.obtenerToken() } returns "jwt"
        every { almacenamiento.obtenerId() } returns 7L
        every { almacenamiento.obtenerNombre() } returns "Ana"
        every { almacenamiento.obtenerEmail() } returns "ana@kaiju.cl"
        every { almacenamiento.obtenerRol() } returns "CLIENTE"
        every { almacenamiento.obtenerTelefono() } returns ""
        coEvery { repositorio.perfil() } throws IOException("Sin conexión")
        val modelo = modelo()
        modelo.cargarSesionGuardada()
        advanceUntilIdle()
        assertNotNull(modelo.sesion.value)
        assertTrue(modelo.mensaje.value.contains("Sin conexión"))
    }

    @Test
    fun cierraSesionYEliminaDatosLocales() {
        val modelo = modelo()
        modelo.cerrarSesion()
        assertNull(modelo.sesion.value)
        verify { almacenamiento.limpiar() }
    }

    @Test
    fun recuperaContraseña() = runTest {
        coEvery { repositorio.recuperar("ana@kaiju.cl") } returns RecuperacionRemota("Revisa el correo", "token-demo")
        val modelo = modelo()
        modelo.solicitarRecuperacion("ana@kaiju.cl")
        advanceUntilIdle()
        assertEquals("token-demo", modelo.recuperacion.value?.tokenDesarrollo)
    }

    @Test
    fun restableceContraseña() = runTest {
        coEvery { repositorio.restablecer("token-demo", "nuevaClave123") } returns Unit
        val modelo = modelo()
        modelo.restablecerPassword("token-demo", "nuevaClave123")
        advanceUntilIdle()
        assertEquals("Contraseña actualizada. Ya puedes iniciar sesión.", modelo.mensaje.value)
        assertNull(modelo.recuperacion.value)
    }

    @Test
    fun actualizaPerfil() = runTest {
        every { almacenamiento.obtenerToken() } returns "jwt"
        coEvery { repositorio.actualizarPerfil("Ana", "123") } returns perfil()
        val modelo = modelo()
        modelo.actualizarPerfil("Ana", "123")
        advanceUntilIdle()
        assertEquals("Perfil actualizado.", modelo.mensaje.value)
        assertEquals("Ana", modelo.sesion.value?.nombre)
    }

    @Test
    fun administraUsuarios() = runTest {
        coEvery { repositorio.crearUsuario("Luis", "luis@kaiju.cl", "clave1234", "123", "VENDEDOR") } returns perfil()
        coEvery { repositorio.listarUsuarios() } returns listOf(perfil())
        val modelo = modelo()
        modelo.crearUsuario("Luis", "luis@kaiju.cl", "clave1234", "123", "VENDEDOR")
        advanceUntilIdle()
        assertEquals(1, modelo.usuarios.value.size)
        assertEquals("Usuario creado correctamente.", modelo.mensaje.value)
    }

    @Test
    fun muestraMensajeParaErrorDeAutenticacion() = runTest {
        coEvery { repositorio.iniciarSesion(any(), any()) } throws HttpException(
            Response.error<Any>(401, ResponseBody.create(null, "Unauthorized"))
        )
        val modelo = modelo()
        modelo.iniciarSesion("ana@kaiju.cl", "incorrecta")
        advanceUntilIdle()
        assertEquals("Credenciales incorrectas o sesión vencida.", modelo.mensaje.value)
    }

    @Test
    fun cargarSesionSinTokenNoEjecutaConsulta() = runTest {
        every { almacenamiento.obtenerToken() } returns null
        val modelo = modelo()
        modelo.cargarSesionGuardada()
        advanceUntilIdle()
        assertNull(modelo.sesion.value)
        coVerify(exactly = 0) { repositorio.perfil() }
    }
}
