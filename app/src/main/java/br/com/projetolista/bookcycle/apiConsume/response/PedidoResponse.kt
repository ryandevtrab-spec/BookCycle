package br.com.projetolista.bookcycle.apiConsume.response

import java.io.Serializable
import java.util.Date

data class PedidoResponse(
    val idPedido: Int,
    val dataCompra: Date,
    val statusPedido: String
): Serializable
