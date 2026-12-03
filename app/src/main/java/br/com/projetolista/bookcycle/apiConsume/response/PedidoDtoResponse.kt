package br.com.projetolista.bookcycle.apiConsume.response

import com.google.gson.annotations.SerializedName

data class PedidoDtoResponse(
    @SerializedName("idCliente") val idCliente: Int,
    @SerializedName("idPedido") val idPedido: Int,
    @SerializedName("dataCompra") val dataCompra: String?,
    @SerializedName("statusPedido") val statusPedido: String?,
    @SerializedName("livros") val livros: List<LivroPedidoDtoResponse>,
    @SerializedName("endereco") val endereco: EnderecoEntregaDtoResponse?,
    @SerializedName("nomeVendedor") val nomeVendedor: String,
    @SerializedName("idVendedor") val idVendedor: Int
)
