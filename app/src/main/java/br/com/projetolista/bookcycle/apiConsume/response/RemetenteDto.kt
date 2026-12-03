package br.com.projetolista.bookcycle.apiConsume.response

import com.google.gson.annotations.SerializedName

data class RemetenteDto(
    @SerializedName("id_usuario")
    val idUsuario: Int,

    @SerializedName("nome_usuario")
    val nomeUsuario: String,

    val email: String,

    @SerializedName("imagem_perfil")
    val imagemPerfil: String? // Necessário para carregar a foto no Glide
)
