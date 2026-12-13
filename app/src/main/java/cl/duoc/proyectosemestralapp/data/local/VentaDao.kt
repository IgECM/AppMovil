package cl.duoc.proyectosemestralapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDao {

    @Query("SELECT * FROM ventas ORDER BY fechaRegistro DESC, servidorId DESC")
    fun obtenerVentas(): Flow<List<VentaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarVentas(ventas: List<VentaEntity>)

    @Query("DELETE FROM ventas")
    suspend fun eliminarVentas()
}