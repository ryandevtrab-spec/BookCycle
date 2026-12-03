package br.com.projetolista.bookcycle.apiConsume.request
import com.google.gson.annotations.SerializedName

data class EntregaRequestDto(
    @SerializedName("idPedido") val idPedido: Int,
    @SerializedName("chaveEntrega") val chaveEntrega: String
)