package cl.duoc.proyectosemestralapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY nombre ASC")
    fun obtenerProductos(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE servidorId IS NOT NULL ORDER BY nombre ASC")
    fun obtenerProductosServidor(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): ProductoEntity?

    @Query("SELECT * FROM productos WHERE codigo = :codigo LIMIT 1")
    suspend fun buscarPorCodigo(codigo: String): ProductoEntity?

    @Insert
    suspend fun insertarProducto(producto: ProductoEntity)

    @Update
    suspend fun actualizarProducto(producto: ProductoEntity)

    @Query("DELETE FROM productos WHERE servidorId IS NOT NULL")
    suspend fun eliminarProductosServidor()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarProductosServidor(productos: List<ProductoEntity>)
}
