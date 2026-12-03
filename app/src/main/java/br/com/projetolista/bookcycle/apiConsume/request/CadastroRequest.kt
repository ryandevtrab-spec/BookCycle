package br.com.projetolista.bookcycle.apiConsume.request

import okhttp3.MultipartBody

data class CadastroRequest(
    val nomeUsuario: String,
    val email: String,
    val senha: String,
    val telefone: String,
    val rua: String,
    val numero: String,
    val bairro: String,
    val cidade: String,
    val estado: String,
    val cep: String,

)