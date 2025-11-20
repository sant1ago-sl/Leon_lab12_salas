package com.salas.lab12salas

import com.google.firebase.firestore.DocumentId

data class Curso(
    @DocumentId
    val id: String? = null,
    val nombre: String = "",
    val idUsuario: String = ""
)
