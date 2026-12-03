package br.com.projetolista.bookcycle.apiConsume.response
import java.io.Serializable
import com.google.gson.annotations.SerializedName

data class LivrosFindAllResponse(
    @SerializedName("id_livro")
    val id_livro: Int?,
    val titulo: String?,
    val preco: String?,
    @SerializedName("imagem")
    val primeiraImagem: String?
): Serializable