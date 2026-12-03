package br.com.projetolista.bookcycle.apiConsume.request

import java.io.Serializable
import java.sql.Time
import java.util.Date

data class PedidoRequest(
    val idUsuario: Int,
    val idLivros: List<Int>,
    val cep: String,
    val rua: String,
    val numero: String,
    val bairro: String,
    val cidade: String,
    val estado: String,
    val dataEntrega: String,
    val horaEntrega: String
): Serializable
