package br.com.projetolista.bookcycle.apiConsume.response

import java.time.LocalDate

data class ChamadoResponseDTO(
    val idChamado: Int? = null,
    val idSuporte: Int? = null,
    val idPedido: Int? = null,
    val tipoSolicitacao: String? = null,
    val descricao: String? = null,
    val status: String? = null,
    val dataAbertura: String? = null,
    val dataFechamento: String? = null,
    val prioridade: String? = null,
    val imagens: List<String>? = null
)