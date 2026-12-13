package cl.duoc.proyectosemestralapp

import cl.duoc.proyectosemestralapp.data.remoto.AuthRemota
import cl.duoc.proyectosemestralapp.data.remoto.PerfilRemoto
import cl.duoc.proyectosemestralapp.data.remoto.RecuperacionRemota
import cl.duoc.proyectosemestralapp.data.remoto.ServicioUsuarios
import cl.duoc.proyectosemestralapp.data.repositorio.AutenticacionRepositorio
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class AutenticacionRepositorioTest {
    private val servicio = mockk<ServicioUsuarios>()
    private val repositorio = AutenticacionRepositorio(servicio)

    private fun auth() = AuthRemota("jwt", "Bearer", 1, "Ana", "ana@kaiju.cl", "CLIENTE")
    private fun perfil() = PerfilRemoto(1, "Ana", "ana@kaiju.cl", "+56911111111", "CLIENTE")

    @Test
    fun iniciaSesionConCorreoNormalizado() = runBlocking {
        coEvery { servicio.iniciarSesion(any()) } returns auth()
        assertEquals("jwt", repositorio.iniciarSesion(" ana@kaiju.cl ", "clave1234").token)
        coVerify { servicio.iniciarSesion(match { it.email == "ana@kaiju.cl" && it.password == "clave1234" }) }
    }

    @Test
    fun registraClienteConDatosLimpios() = runBlocking {
        coEvery { servicio.registrar(any()) } returns auth()
        repositorio.registrar(" Ana ", " ana@kaiju.cl ", "clave1234", " 123 ")
        coVerify {
            servicio.registrar(match {
                it.nombre == "Ana" && it.email == "ana@kaiju.cl" &&
                    it.password == "clave1234" && it.telefono == "123"
            })
        }
    }

    @Test
    fun solicitaRecuperacion() = runBlocking {
        coEvery { servicio.recuperar(any()) } returns RecuperacionRemota("Enviado", null)
        assertEquals("Enviado", repositorio.recuperar(" ana@kaiju.cl ").mensaje)
        coVerify { servicio.recuperar(match { it.email == "ana@kaiju.cl" }) }
    }

    @Test
    fun restableceConTokenLimpio() = runBlocking {
        coEvery { servicio.restablecer(any()) } returns Unit
        repositorio.restablecer(" token ", "nuevaClave123")
        coVerify { servicio.restablecer(match { it.token == "token" && it.password == "nuevaClave123" }) }
    }

    @Test
    fun consultaPerfil() = runBlocking {
        coEvery { servicio.perfil() } returns perfil()
        assertEquals("Ana", repositorio.perfil().nombre)
    }

    @Test
    fun actualizaPerfilConDatosLimpios() = runBlocking {
        coEvery { servicio.actualizarPerfil(any()) } returns perfil()
        repositorio.actualizarPerfil(" Ana ", " 123 ")
        coVerify { servicio.actualizarPerfil(match { it.nombre == "Ana" && it.telefono == "123" }) }
    }

    @Test
    fun listaUsuarios() = runBlocking {
        coEvery { servicio.listarUsuarios() } returns listOf(perfil())
        assertEquals(1, repositorio.listarUsuarios().size)
    }

    @Test
    fun creaUsuarioConRolIndicado() = runBlocking {
        coEvery { servicio.crearUsuario(any()) } returns perfil()
        repositorio.crearUsuario(" Ana ", " ana@kaiju.cl ", "clave1234", " 123 ", "VENDEDOR")
        coVerify {
            servicio.crearUsuario(match {
                it.nombre == "Ana" && it.email == "ana@kaiju.cl" &&
                    it.telefono == "123" && it.rol == "VENDEDOR"
            })
        }
    }
}
