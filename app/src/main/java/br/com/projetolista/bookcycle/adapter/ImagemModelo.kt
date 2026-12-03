package br.com.projetolista.bookcycle.adapter

import android.net.Uri

data class ImagemModelo(
    val id: String = java.util.UUID.randomUUID().toString(),
    val uri: Uri
)