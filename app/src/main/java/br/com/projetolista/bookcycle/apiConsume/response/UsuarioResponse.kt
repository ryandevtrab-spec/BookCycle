package br.com.projetolista.bookcycle.apiConsume.response

import com.google.gson.annotations.SerializedName

data class UsuarioResponse(
    @SerializedName("id_usuario")
    val idUsuario: Int,
    @SerializedName("email")
    val email: String,
    @SerializedName("nome_usuario")
    val nome_usuario: String,
    @SerializedName("imagem_perfil")
    val imagemPerfil: String? = null
)