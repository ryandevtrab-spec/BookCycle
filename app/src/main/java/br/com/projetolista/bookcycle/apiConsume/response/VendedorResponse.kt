package br.com.projetolista.bookcycle.apiConsume.response

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class VendedorResponse(
    val ind_usuario: Int,
    @SerializedName("nome_usuario")
    val nome_vendedor: String,
    val email: String,
    val imagem_perfil: String,
    val telefone: String
): Serializable
