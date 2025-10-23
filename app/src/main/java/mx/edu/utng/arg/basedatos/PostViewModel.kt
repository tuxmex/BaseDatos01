package mx.edu.utng.arg.basedatos

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.launch

class PostViewModel(application: Application)
    : AndroidViewModel(application){
     private val dao = Room.databaseBuilder(
         application,
         AppDatabase::class.java,
         "diario_db"
     ).build().postDao()

    private val _posts =
        mutableStateOf<List
        <PostEntity>>(emptyList())

    val posts: State<List<PostEntity>> = _posts

    init {
        //Cargar datos de las publicaciones
        loadPosts()
    }

    fun loadPosts(){
        viewModelScope.launch {
            _posts.value = dao.getAll()
        }
    }
    //Funcion que agrega nueva publicacion
    fun addPost(content: String){
        viewModelScope.launch {
            //Insertar el post
            dao.insert(PostEntity(content=content))
            //Liste con cambios
            loadPosts()
        }
    }

    //Funcion que elimine un Post
    fun deletePost(post: PostEntity){
        viewModelScope.launch {
            dao.delete(post)
            loadPosts()
        }
    }




}