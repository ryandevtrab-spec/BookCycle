package br.com.projetolista.bookcycle.apiConsume.request

data class NotificacaoRequest(
    val idRemetente: Int,
    val idDestinatario: Int,
    val texto: String
)
