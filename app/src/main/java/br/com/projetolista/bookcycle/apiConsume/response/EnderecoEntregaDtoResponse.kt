package br.com.projetolista.bookcycle.apiConsume.response

import com.google.gson.annotations.SerializedName

data class EnderecoEntregaDtoResponse(
    @SerializedName("cep") val cep: String,
    @SerializedName("rua") val rua: String,
    @SerializedName("numero") val numero: String,
    @SerializedName("bairro") val bairro: String,
    @SerializedName("cidade") val cidade: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("dataEntrega") val dataEntrega: String?,
    @SerializedName("horaEntrega") val horaEntrega: String?
)
