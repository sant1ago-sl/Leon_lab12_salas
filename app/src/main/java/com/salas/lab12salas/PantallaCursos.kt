package com.salas.lab12salas

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCursos(
    alAgregar: () -> Unit,
    alEditar: (String) -> Unit,
    alSalir: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val contexto = LocalContext.current
    var listaDeCursos by remember { mutableStateOf(emptyList<Curso>()) }
    var estaCargando by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val auth = Firebase.auth
        val db = Firebase.firestore
        val usuario = auth.currentUser

        if (usuario == null) {
            alSalir()
            return@LaunchedEffect
        }

        db.collection("cursos")
            .whereEqualTo("idUsuario", usuario.uid)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(contexto, "Error al cargar los cursos", Toast.LENGTH_SHORT).show()
                    estaCargando = false
                    return@addSnapshotListener
                }
                if (snapshots != null) {
                    listaDeCursos = snapshots.toObjects(Curso::class.java)
                }
                estaCargando = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Cursos") },
                actions = {
                    IconButton(onClick = alSalir) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = alAgregar) {
                Icon(Icons.Default.Add, contentDescription = "Agregar curso")
            }
        }
    ) { padding ->
        if (estaCargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (listaDeCursos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No tienes cursos. ¡Agrega uno nuevo!")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(items = listaDeCursos, key = { curso -> curso.id!! }) { curso ->
                    ItemCurso(
                        curso = curso,
                        onEdit = { id -> alEditar(id) },
                        onDelete = { id ->
                            coroutineScope.launch {
                                try {
                                    Firebase.firestore.collection("cursos").document(id).delete().await()
                                    Toast.makeText(contexto, "Curso eliminado", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(contexto, "Error al eliminar: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
fun ItemCurso(curso: Curso, onEdit: (String) -> Unit, onDelete: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = curso.nombre, modifier = Modifier.weight(1f))
        IconButton(onClick = { curso.id?.let { onEdit(it) } }) {
            Icon(Icons.Default.Edit, contentDescription = "Editar")
        }
        IconButton(onClick = { curso.id?.let { onDelete(it) } }) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
        }
    }
}
