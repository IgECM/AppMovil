package cl.duoc.proyectosemestralapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.proyectosemestralapp.data.repositorio.ServidorRepositorio
import cl.duoc.proyectosemestralapp.data.repositorio.SincronizacionRepositorio

class ServidorViewModelFactory(
    private val repositorio: ServidorRepositorio,
    private val sincronizador: SincronizacionRepositorio
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(ServidorViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return ServidorViewModel(
                repositorio,
                sincronizador
            ) as T
        }

        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}