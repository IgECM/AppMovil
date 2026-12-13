package cl.duoc.proyectosemestralapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Query("SELECT * FROM movimientos ORDER BY fechaRegistro DESC, id DESC")
    fun obtenerMovimientos(): Flow<List<MovimientoEntity>>

    @Query("""
        SELECT * FROM movimientos
        WHERE servidorId IS NOT NULL
        ORDER BY fechaRegistroServidor DESC, servidorId DESC
    """)
    fun obtenerMovimientosServidor(): Flow<List<MovimientoEntity>>

    @Insert
    suspend fun insertarMovimiento(movimiento: MovimientoEntity)

    @Query("DELETE FROM movimientos WHERE servidorId IS NOT NULL")
    suspend fun eliminarMovimientosServidor()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMovimientosServidor(movimientos: List<MovimientoEntity>)
}
