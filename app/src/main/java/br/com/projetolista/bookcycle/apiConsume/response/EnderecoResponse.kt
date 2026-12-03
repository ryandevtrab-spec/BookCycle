package br.com.projetolista.bookcycle.apiConsume.response

data class EnderecoResponse(
    val rua: String?,       // Pode ser "logradouro" dependendo do seu backend
    val bairro: String?,
    val cidade: String?,    // Pode ser "localidade"
    val estado: String?     // Pode ser "uf"
)
