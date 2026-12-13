package cl.duoc.proyectosemestralapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ventas")
data class VentaEntity(
    @PrimaryKey
    val servidorId: Long,
    val productoServidorId: Long,
    val codigoProducto: String,
    val cantidad: Int,
    val precioUnitario: Int,
    val total: Long,
    val fechaRegistro: String
)