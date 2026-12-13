package cl.duoc.proyectosemestralapp.data.sincronizacion

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network

class MonitorConexion(contexto: Context) {

    private val contextoAplicacion = contexto.applicationContext

    private val administradorRed = contextoAplicacion.getSystemService(
        Context.CONNECTIVITY_SERVICE
    ) as ConnectivityManager

    private var registrado = false

    private val callback = object : ConnectivityManager.NetworkCallback() {

        override fun onAvailable(network: Network) {
            ProgramadorSincronizacion.programarPorReconexion(
                contextoAplicacion
            )
        }
    }

    fun iniciar() {
        if (registrado) return

        administradorRed.registerDefaultNetworkCallback(callback)
        registrado = true
    }

    fun detener() {
        if (!registrado) return

        try {
            administradorRed.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        }

        registrado = false
    }
}