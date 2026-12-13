package cl.duoc.proyectosemestralapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import cl.duoc.proyectosemestralapp.data.local.AppDatabase
import cl.duoc.proyectosemestralapp.data.repositorio.ServidorRepositorio
import cl.duoc.proyectosemestralapp.data.repositorio.SincronizacionRepositorio
import cl.duoc.proyectosemestralapp.data.sincronizacion.MonitorConexion
import cl.duoc.proyectosemestralapp.data.sincronizacion.ProgramadorSincronizacion
import cl.duoc.proyectosemestralapp.seguridad.AlmacenSesion
import cl.duoc.proyectosemestralapp.ui.pantallas.PantallaAcceso
import cl.duoc.proyectosemestralapp.ui.pantallas.PantallaServidor
import cl.duoc.proyectosemestralapp.ui.theme.ProyectoSemestralAppTheme
import cl.duoc.proyectosemestralapp.ui.viewmodel.AutenticacionViewModel
import cl.duoc.proyectosemestralapp.ui.viewmodel.CatalogoViewModel
import cl.duoc.proyectosemestralapp.ui.viewmodel.ServidorViewModel
import cl.duoc.proyectosemestralapp.ui.viewmodel.ServidorViewModelFactory

class MainActivity : ComponentActivity() {

    private val modeloServidor: ServidorViewModel by viewModels {
        val baseDatos = AppDatabase.getDatabase(applicationContext)
        val sincronizador = SincronizacionRepositorio(baseDatos)
        ServidorViewModelFactory(ServidorRepositorio(), sincronizador)
    }

    private val modeloCatalogo: CatalogoViewModel by viewModels()
    private val modeloAutenticacion: AutenticacionViewModel by viewModels()
    private lateinit var monitorConexion: MonitorConexion

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AlmacenSesion.inicializar(applicationContext)
        modeloAutenticacion.cargarSesionGuardada()

        monitorConexion = MonitorConexion(applicationContext)
        ProgramadorSincronizacion.programar(applicationContext)

        setContent {
            val sesion by modeloAutenticacion.sesion.collectAsState()
            ProyectoSemestralAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (sesion == null) {
                        PantallaAcceso(modeloAutenticacion)
                    } else {
                        PantallaServidor(
                            modeloVista = modeloServidor,
                            modeloCatalogo = modeloCatalogo,
                            sesion = sesion!!,
                            modeloAutenticacion = modeloAutenticacion
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        monitorConexion.iniciar()
    }

    override fun onStop() {
        monitorConexion.detener()
        super.onStop()
    }
}
