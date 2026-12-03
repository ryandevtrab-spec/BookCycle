package br.com.projetolista.bookcycle.apiConsume.response

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class LivroPedidoDtoResponse(
    @SerializedName("idLivro") val idLivro: Int,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("preco") val preco: Double,
    @SerializedName("imagem") val imagem: String?
): Serializable
