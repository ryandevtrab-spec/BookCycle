package br.com.projetolista.bookcycle.apiConsume.request

import okhttp3.MultipartBody

data class LivroRequest(
    val titulo: String?,
    val autor: String?,
    val isbn: String?,
    val estado: String?,
    val sinopse: String?,
    val generos: String?,
    val descricao: String?,
    val ano: String?,
)
