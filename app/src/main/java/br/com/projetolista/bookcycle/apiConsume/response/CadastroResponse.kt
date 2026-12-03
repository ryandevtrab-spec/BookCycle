package br.com.projetolista.bookcycle.apiConsume.response

import com.google.gson.annotations.SerializedName

data class CadastroResponse(
    @SerializedName("id_usuario")
    val idUsuario: Long,
    val email: String,
    val senha: String

)