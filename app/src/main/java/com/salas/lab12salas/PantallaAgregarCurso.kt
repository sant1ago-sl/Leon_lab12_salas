package com.salas.lab12salas

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
fun PantallaAgregarCurso(
    alVolver: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val contexto = LocalContext.current

    var nombreDelCurso by remember { mutableStateOf("") }
    var estaCargando by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Curso") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = nombreDelCurso,
                onValueChange = { nombreDelCurso = it },
                label = { Text("Nombre del curso") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    coroutineScope.launch {
                        estaCargando = true
                        try {
                            val usuario = Firebase.auth.currentUser
                            if (usuario != null) {
                                val cursoNuevo = Curso(nombre = nombreDelCurso, idUsuario = usuario.uid)
                                Firebase.firestore.collection("cursos").add(cursoNuevo).await()
                                Toast.makeText(contexto, "Curso agregado", Toast.LENGTH_SHORT).show()
                                estaCargando = false
                                alVolver()
                            } else {
                                Toast.makeText(contexto, "Error: Usuario no autenticado", Toast.LENGTH_SHORT).show()
                                estaCargando = false
                            }
                        } catch (e: Exception) {
                            Toast.makeText(contexto, "Error al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
                            estaCargando = false
                        }
                    }
                },
                enabled = nombreDelCurso.isNotBlank() && !estaCargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estaCargando) "Guardando..." else "Guardar")
            }
        }
    }
}
