package mx.edu.utng.arg.basedatos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

//Funcion de Dao es definir las operaciones
//Insercion, Modificacion, Eliminacion, Consulta
@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY id DESC")
    fun getAll():List<PostEntity>

    @Insert
    fun insert(post: PostEntity)

    @Delete
    fun delete(post: PostEntity)

    @Update
    fun update(post: PostEntity): Int

    @Query("SELECT * FROM posts WHERE id = :id")
     fun getById(id: Int): PostEntity


}