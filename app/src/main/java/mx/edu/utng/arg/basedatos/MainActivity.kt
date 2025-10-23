package mx.edu.utng.arg.basedatos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mx.edu.utng.arg.basedatos.ui.theme.BaseDatosTheme

class MainActivity : ComponentActivity() {

    private lateinit var postDao: PostDao
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase.getDatabase(this)

        postDao = db.postDao()

        setContent {
            enableEdgeToEdge()
            setContent {
                BaseDatosTheme {
                    PantallaPrincipal(postDao)
                }
            }
        }
    }

    @Composable
    fun Greeting(name: String, modifier: Modifier = Modifier) {
        Text(
            text = "Hello $name!",
            modifier = modifier
        )
    }

    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        BaseDatosTheme {
            Greeting("Android")
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PantallaPrincipal(postDao: PostDao) {
        val scope = rememberCoroutineScope()
        var posts by remember { mutableStateOf<List<PostEntity>>(emptyList()) }
        var text by remember { mutableStateOf("") }
        var editingPost by remember { mutableStateOf<PostEntity?>(null) }

        //Cargar lista
        LaunchedEffect(Unit) {
            posts = postDao.getAll()
        }

        fun refresh() {
            scope.launch {
                posts = postDao.getAll()
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Text("Mi diario con Persistencia")
                    }
                )
            }, content = { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            label = { "¿Que estas pensando?" }
                        )
                        Button(onClick = {
                            if (editingPost == null) {
                                postDao.insert(PostEntity(content = text))
                                editingPost = null
                            } else {
                                editingPost!!.content = text
                                postDao.delete(editingPost!!)
                                postDao.insert(PostEntity(content = text))
                                editingPost = null
                            }
                            text = ""
                            refresh()
                        }) {
                            if (editingPost == null) {
                                Text("Guardar")
                            } else {
                                Text("Editar")
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(posts) { post ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Row {
                                        Text(post.content)
                                        Row {
                                            TextButton(onClick = {
                                                editingPost = post
                                                text = post.content
                                            }) {
                                                Text("Editar")
                                            }
                                            TextButton(onClick = {
                                                postDao.delete(post)
                                                refresh()
                                            }) {
                                                Text("Eliminar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            })}
    }
