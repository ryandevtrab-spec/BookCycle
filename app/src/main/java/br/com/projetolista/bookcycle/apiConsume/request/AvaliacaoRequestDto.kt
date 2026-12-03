package br.com.projetolista.bookcycle.apiConsume.request

data class AvaliacaoRequestDto(
    val idUsuarioRemetente: Int,
    val idUsuarioDestinatario: Int,
    val nota: Int,
    val comentario: String
)
