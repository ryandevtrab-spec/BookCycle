package br.com.projetolista.bookcycle.apiConsume.request

import java.io.Serializable

data class PagamentoRequest(
    val idPedido: Int,
    val valor: Double,
    val metodo: String,
    val parcela: Int
): Serializable
