package cl.duoc.proyectosemestralapp.data.sincronizacion

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ProgramadorSincronizacion {

    private const val TRABAJO_INICIAL = "kaiju_sincronizacion_inicial"
    private const val TRABAJO_PERIODICO = "kaiju_sincronizacion_periodica"
    private const val TRABAJO_RECONEXION = "kaiju_sincronizacion_reconexion"

    private fun obtenerRestricciones(): Constraints {
        return Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    }

    fun programar(contexto: Context) {

        val restricciones = obtenerRestricciones()

        val trabajoInicial = OneTimeWorkRequest.Builder(
            SincronizacionWorker::class.java
        )
            .setConstraints(restricciones)
            .build()

        WorkManager.getInstance(contexto).enqueueUniqueWork(
            TRABAJO_INICIAL,
            ExistingWorkPolicy.KEEP,
            trabajoInicial
        )

        val trabajoPeriodico = PeriodicWorkRequest.Builder(
            SincronizacionWorker::class.java,
            15,
            TimeUnit.MINUTES
        )
            .setConstraints(restricciones)
            .build()

        WorkManager.getInstance(contexto).enqueueUniquePeriodicWork(
            TRABAJO_PERIODICO,
            ExistingPeriodicWorkPolicy.KEEP,
            trabajoPeriodico
        )
    }

    fun programarPorReconexion(contexto: Context) {

        val trabajo = OneTimeWorkRequest.Builder(
            SincronizacionWorker::class.java
        )
            .setConstraints(obtenerRestricciones())
            .build()

        WorkManager.getInstance(contexto).enqueueUniqueWork(
            TRABAJO_RECONEXION,
            ExistingWorkPolicy.KEEP,
            trabajo
        )
    }
}