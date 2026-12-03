package br.com.projetolista.bookcycle.apiConsume.response

import java.io.Serializable
import java.time.LocalDate

data class AvaliacaoResponse(
    val IdAvaliacao: Int,
    val idUsuarioRemetente: Int,
    val nomeRemetente: String,
    val imagemRemetente : String,
    val idUsuarioDestinatario: Int,
    val nota: Int,
    val emailRemetente: String?,
    val comentario : String?,
    val dataAvaliacao: String
): Serializable