package br.com.projetolista.bookcycle.apiConsume.request

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class FavoritoRequest(
    @SerializedName("id_usuario")
    val idUsuario: Int?,
    @SerializedName("id_livro")
    val idLivro: Int?
): Serializable
