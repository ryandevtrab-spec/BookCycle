package br.com.projetolista.bookcycle.modelo

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class LivroModelo(
    @SerializedName("id_livro")
    val id_livro: Int,

    @SerializedName("id_vendedor")
    val id_vendedor: Int,

    @SerializedName("nome_vendedor")
    val nome_vendedor: String,

    @SerializedName("imagem_perfil_vendedor")
    val imagem_perfil_vendedor: String?,

    @SerializedName("email_vendedor")
    val email_vendedor: String,

    @SerializedName("titulo")
    val titulo: String,

    @SerializedName("autor")
    val autor: String,

    @SerializedName("descricao")
    val disciplina_genero: String?,

    @SerializedName("preco")
    val preco: Double,

    @SerializedName("imagem")
    val imagem: List<String>?,
): Serializable
