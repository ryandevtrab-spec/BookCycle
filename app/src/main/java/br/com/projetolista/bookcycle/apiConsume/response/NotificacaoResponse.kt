package br.com.projetolista.bookcycle.apiConsume.response

data class NotificacaoResponse(
    val idNotificacao: Int,
    val remetente: RemetenteDto,
    val texto: String,
    val dataEnvio: String
)
