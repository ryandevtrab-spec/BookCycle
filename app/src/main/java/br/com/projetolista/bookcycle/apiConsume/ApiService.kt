package br.com.projetolista.bookcycle.apiConsume

import br.com.projetolista.bookcycle.apiConsume.request.AvaliacaoRequestDto
import br.com.projetolista.bookcycle.apiConsume.request.CepRequest
import br.com.projetolista.bookcycle.apiConsume.request.EntregaRequestDto
import br.com.projetolista.bookcycle.apiConsume.request.FavoritoRequest
import br.com.projetolista.bookcycle.apiConsume.request.GeneroLivroRequest
import br.com.projetolista.bookcycle.apiConsume.request.IdUsuarioRequest
import br.com.projetolista.bookcycle.apiConsume.request.IsbnRequest
import br.com.projetolista.bookcycle.apiConsume.request.ListaFavoritosRequest
import br.com.projetolista.bookcycle.apiConsume.request.LoginRequest
import br.com.projetolista.bookcycle.apiConsume.request.NotificacaoRequest
import br.com.projetolista.bookcycle.apiConsume.request.PagamentoRequest
import br.com.projetolista.bookcycle.apiConsume.request.PedidoRequest
import br.com.projetolista.bookcycle.apiConsume.request.TituloLivroRequest
import br.com.projetolista.bookcycle.apiConsume.response.AvaliacaoResponse
import br.com.projetolista.bookcycle.apiConsume.response.ChamadoResponseDTO
import br.com.projetolista.bookcycle.apiConsume.response.EnderecoResponse
import br.com.projetolista.bookcycle.apiConsume.response.LivroIsbnResponse
import br.com.projetolista.bookcycle.apiConsume.response.LivrosFindAllResponse
import br.com.projetolista.bookcycle.apiConsume.response.NotificacaoResponse
import br.com.projetolista.bookcycle.apiConsume.response.PedidoDtoResponse
import br.com.projetolista.bookcycle.apiConsume.response.PedidoResponse
import br.com.projetolista.bookcycle.apiConsume.response.UsuarioResponse
import br.com.projetolista.bookcycle.apiConsume.response.VendedorResponse
import br.com.projetolista.bookcycle.modelo.LivroModelo
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/realizarLogin")
    suspend fun realizarLogin(
        @Body request: LoginRequest
    ): Response<UsuarioResponse>

    @Multipart
    @POST("api/pessoaFisica")
    suspend fun cadastrarPessoaFisica(
        @Part("nome_usuario") nomeUsuario: RequestBody,
        @Part("email") email: RequestBody,
        @Part("senha") senha: RequestBody,
        @Part("cpf") cpf: RequestBody,
        @Part("data_nascimento") dataNascimento: RequestBody,
        @Part("genero") genero: RequestBody,
        @Part("telefone") telefone: RequestBody,
        @Part("cep") cep: RequestBody,
        @Part("rua") rua: RequestBody,
        @Part("numero") numero: RequestBody,
        @Part("bairro") bairro: RequestBody,
        @Part("cidade") cidade: RequestBody,
        @Part("estado") estado: RequestBody,
        @Part arquivoImagem: MultipartBody.Part
    ): Response<UsuarioResponse>

    @POST("api/consultar-cep")
    suspend fun consultarCep(
        @Body request: CepRequest
    ): Response<EnderecoResponse>

    @Multipart
    @POST("book/postLivro")
    suspend fun postarLivro(
        @Query("idUsuario") idUsuario: Int,
        @Part("titulo") titulo: RequestBody,
        @Part("autor") autor: RequestBody,
        @Part("tipo") tipo: RequestBody,
        @Part("genero") genero: RequestBody,
        @Part("isbn") isbn: RequestBody,
        @Part("preco") preco: RequestBody,
        @Part("estado") estado: RequestBody,
        @Part("descricao") descricao: RequestBody,
        @Part arquivoImagens: List<MultipartBody.Part>
    ): Response<LivroIsbnResponse>

    @POST("book/pesquisarIsbn")
    suspend fun pesquisarIsbn(
        @Body request: IsbnRequest
    ): Response<LivroIsbnResponse>

    @GET("book/LivrosFindAll")
    suspend fun livrosFindAll(): Response<List<LivroModelo>>

    @POST("book/pesquisarGenero")
    suspend fun pesquisarGenero(
        @Body request: GeneroLivroRequest
    ): Response<List<LivroModelo>>

    @POST("book/pesquisarTitulo")
    suspend fun pesquisarTitulo(
        @Body request: TituloLivroRequest
    ): Response<List<LivroModelo>>

    @POST("book/pesquisarId")
    suspend fun pesquisarId(
        @Body request: IdUsuarioRequest
    ): Response<List<LivroModelo>>

    @POST("pedido/criarPedido")
    suspend fun criarPedido(
        @Body request: PedidoRequest
    ): Response<PedidoResponse>

    @POST("book/favoritar")
    suspend fun favoritarLivro(
        @Body request: FavoritoRequest
    ): Response<Unit>

    @DELETE("book/desfavoritar/{idUsuario}/{idLivro}")
    suspend fun desfavoritarLivro(
        @Path("idUsuario") idUsuario: Int,
        @Path("idLivro") idLivro: Int
    ): Response<Unit>

    @POST("book/listarFavoritos")
    suspend fun listarFavoritos(
        @Body request: ListaFavoritosRequest
    ): Response<List<LivroModelo>>

    @POST("book/verificarFavorito")
    suspend fun verificarFavorito(
        @Body request: FavoritoRequest
    ): Response<Boolean>
    // ==========================================
    // VISÃO DO COMPRADOR
    // ==========================================

    @GET("pedido/usuario/{id}")
    suspend fun buscarMeusPedidos(
        @Path("id") idUsuario: Int
    ): Response<List<PedidoDtoResponse>>

    @PATCH("pedido/{idPedido}/usuario/{idUsuario}/cancelar")
    suspend fun cancelarPedido(
        @Path("idPedido") idPedido: Int,
        @Path("idUsuario") idUsuario: Int
    ): Response<Unit>

    // ==========================================
    // VISÃO DO VENDEDOR (DONO DO LIVRO)
    // ==========================================

    @GET("pedido/vendas/usuario/{id}")
    suspend fun buscarMinhasVendas(
        @Path("id") idUsuario: Int
    ): Response<List<PedidoDtoResponse>>

    @PATCH("pedido/{idPedido}/vendedor/{idVendedor}/aceitar")
    suspend fun aceitarPedido(
        @Path("idPedido") idPedido: Int,
        @Path("idVendedor") idVendedor: Int
    ): Response<Unit>

    @PATCH("pedido/{idPedido}/vendedor/{idVendedor}/recusar")
    suspend fun recusarPedido(
        @Path("idPedido") idPedido: Int,
        @Path("idVendedor") idVendedor: Int
    ): Response<Unit>

    @GET("pedido/{id}")
    suspend fun buscarPedidoPorId(@Path("id") id: Int): Response<PedidoDtoResponse>

    @DELETE("book/deletarLivro/{idLivro}")
    suspend fun apagarLivro(@Path("idLivro") idLivro: Int): Response<Unit>

    @PUT("pedido/confirmar-entrega")
    suspend fun confirmarEntrega(
        @Body request: EntregaRequestDto
    ): Response<ResponseBody>

    @GET("pagamentos/avaliar/usuario/{id}")
    suspend fun buscarAvaliacoesUsuario(@Path("id") id: Int): Response<List<AvaliacaoResponse>>

    @GET("api/buscarUsuarioPorId/{id}")
    suspend fun buscarVendedorPorId(@Path("id") id: Int): Response<VendedorResponse>

    @POST("pagamentos/avaliar/enviar")
    fun enviarAvaliacao(
        @Body request: AvaliacaoRequestDto
    ): Call<AvaliacaoResponse>

    @GET("book/{id}/detalhes")
    suspend fun buscarLivroPorId(@Path("id") idLivro: Int): Response<LivroModelo>

    @PATCH("pedido/{idPedido}/usuario/{idUsuario}/expirar")
    suspend fun expirarPedido(
        @Path("idPedido") idPedido: Int,
        @Path("idUsuario") idUsuario: Int
    ): Response<ResponseBody>

    @POST("pagamentos/processar")
    suspend fun realizarPagamento(
        @Body request: PagamentoRequest
    ): Response<ResponseBody>

    @GET("pedido/{id}/total")
    suspend fun buscarValorTotalDoPedido(
        @Path("id") id: Int
    ): Response<Double>

    @PATCH("pedido/{id}/avaliar")
    suspend fun atualizarStatusParaAvaliado(
        @Path("id") idPedido: Int
    ): Response<ResponseBody>

    @POST("suporte/notificacao/enviar")
    suspend fun enviarNotificacao(
        @Body request: NotificacaoRequest
    ): Response<ResponseBody>

    @GET("pedido/{id}/recibo-entrega")
    suspend fun buscarReciboEntrega(
        @Path("id") idPedido: Int
    ): Response<ResponseBody>

    @GET("suporte/usuario/{idUsuario}")
    suspend fun buscarNotificacoes(
        @Path("idUsuario") idUsuario: Int
    ): Response<List<NotificacaoResponse>>

    @Multipart
    @POST("chamado/criarChamado")
    suspend fun criarChamado(
        @Part("idPedido") idPedido: RequestBody?,
        @Part("tipoSolicitacao") tipoSolicitacao: RequestBody,
        @Part("descricao") descricao: RequestBody,
        @Part("prioridade") prioridade: RequestBody,
        @Part imagens: List<MultipartBody.Part>?
    ): Response<ChamadoResponseDTO>

}