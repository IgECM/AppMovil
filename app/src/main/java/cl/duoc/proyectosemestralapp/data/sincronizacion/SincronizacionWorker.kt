package cl.duoc.proyectosemestralapp.data.sincronizacion

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import cl.duoc.proyectosemestralapp.data.local.AppDatabase
import cl.duoc.proyectosemestralapp.data.repositorio.SincronizacionRepositorio
import cl.duoc.proyectosemestralapp.seguridad.AlmacenSesion
import java.io.IOException
import kotlinx.coroutines.runBlocking
import retrofit2.HttpException

class SincronizacionWorker(
    contexto: Context,
    parametros: WorkerParameters
) : Worker(contexto, parametros) {

    override fun doWork(): Result {

        AlmacenSesion.inicializar(applicationContext)
        if (AlmacenSesion.obtenerToken().isNullOrBlank()) {
            return Result.success()
        }

        return try {

            val baseDatos = AppDatabase.getDatabase(applicationContext)

            val repositorio = SincronizacionRepositorio(baseDatos)

            runBlocking {
                repositorio.sincronizar()
            }

            Result.success()

        } catch (excepcion: HttpException) {

            if (
                excepcion.code() == 408 ||
                excepcion.code() == 429 ||
                excepcion.code() >= 500
            ) {
                Result.retry()
            } else {
                Result.failure()
            }

        } catch (excepcion: IOException) {

            Result.retry()

        } catch (excepcion: Exception) {

            Result.failure()
        }
    }
}