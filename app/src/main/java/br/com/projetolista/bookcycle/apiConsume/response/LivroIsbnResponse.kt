package br.com.projetolista.bookcycle.apiConsume.response

data class LivroIsbnResponse(
    val titulo: String?,
    val autor: String?,
    val isbn: String?,
    val sinopse: String?,
    val generos: String?,
    val descricao: String?,
    val ano: String?
)
