package cl.duoc.proyectosemestralapp.seguridad

interface SesionStorage {
    fun guardar(token: String, id: Long, nombre: String, email: String, rol: String, telefono: String = "")
    fun obtenerToken(): String?
    fun obtenerId(): Long
    fun obtenerNombre(): String
    fun obtenerEmail(): String
    fun obtenerRol(): String
    fun obtenerTelefono(): String
    fun limpiar()
}
