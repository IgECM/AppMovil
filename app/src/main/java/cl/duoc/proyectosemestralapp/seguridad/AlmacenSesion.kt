package cl.duoc.proyectosemestralapp.seguridad

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object AlmacenSesion : SesionStorage {
    private const val ARCHIVO = "kaiju_sesion_segura"
    private const val TOKEN = "token"
    private const val ID = "id"
    private const val NOMBRE = "nombre"
    private const val EMAIL = "email"
    private const val ROL = "rol"
    private const val TELEFONO = "telefono"

    @Volatile
    private var preferencias: android.content.SharedPreferences? = null

    fun inicializar(contexto: Context) {
        if (preferencias != null) return
        synchronized(this) {
            if (preferencias == null) {
                val llave = MasterKey.Builder(contexto.applicationContext)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()
                preferencias = EncryptedSharedPreferences.create(
                    contexto.applicationContext,
                    ARCHIVO,
                    llave,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
            }
        }
    }

    override fun guardar(token: String, id: Long, nombre: String, email: String, rol: String, telefono: String) {
        requireNotNull(preferencias) { "El almacenamiento de sesión no está inicializado." }
            .edit()
            .putString(TOKEN, token)
            .putLong(ID, id)
            .putString(NOMBRE, nombre)
            .putString(EMAIL, email)
            .putString(ROL, rol)
            .putString(TELEFONO, telefono)
            .apply()
    }

    override fun obtenerToken(): String? = preferencias?.getString(TOKEN, null)
    override fun obtenerId(): Long = preferencias?.getLong(ID, -1L) ?: -1L
    override fun obtenerNombre(): String = preferencias?.getString(NOMBRE, "").orEmpty()
    override fun obtenerEmail(): String = preferencias?.getString(EMAIL, "").orEmpty()
    override fun obtenerRol(): String = preferencias?.getString(ROL, "").orEmpty()
    override fun obtenerTelefono(): String = preferencias?.getString(TELEFONO, "").orEmpty()

    override fun limpiar() {
        preferencias?.edit()?.clear()?.apply()
    }
}
