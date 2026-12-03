package br.com.projetolista.bookcycle.apiConsume.request

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ListaFavoritosRequest(
    @SerializedName("id_usuario")
    val idUsuario: Int
): Serializable
