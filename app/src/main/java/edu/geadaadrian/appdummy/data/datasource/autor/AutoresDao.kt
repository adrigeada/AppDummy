package edu.geadaadrian.appdummy.data.datasource.autor

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import edu.geadaadrian.appdummy.data.model.Autor
import kotlinx.coroutines.flow.Flow
@Dao
interface AutoresDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(autor: Autor)

    @Query("SELECT * FROM autores WHERE id = :key")
    fun observar(key: String?): Flow<Autor?>

    @Query("SELECT * FROM autores WHERE id = :key")
    suspend fun obtener(key: String?): Autor?

}