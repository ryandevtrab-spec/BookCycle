package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.adapter.AvaliacaoAdapter
import br.com.projetolista.bookcycle.adapter.LivroAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.IdUsuarioRequest
import br.com.projetolista.bookcycle.apiConsume.response.AvaliacaoResponse
import br.com.projetolista.bookcycle.databinding.ActivityTelaVendedorBinding
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import retrofit2.Response

class TelaVendedorActivity : AppCompatActivity() {
    private lateinit var avaliacaoAdapter: AvaliacaoAdapter
    private lateinit var livroAdapter: LivroAdapter
    private val binding by lazy {
        ActivityTelaVendedorBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        configurarRecyclerView()
        configurarRecyclerViewAvaliacao()

        //------------------------------------------------------------------------------------------

        val id = intent.getIntExtra("VENDEDOR_SELECIONADO", 0)
        buscarAvaliacoes(id)
        val idVendedor = IdUsuarioRequest(id)
        buscarLivrosIdUsuario(idVendedor)
        carregarPerfil(id)
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------
        binding.ivVender.setOnClickListener {
            val intent = Intent(this@TelaVendedorActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@TelaVendedorActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@TelaVendedorActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        binding.sivNotificacao.setOnClickListener {
            intent = Intent(this@TelaVendedorActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
    }
    private fun carregarPerfil(id: Int){
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.buscarVendedorPorId(id)

                if (response.isSuccessful) {
                    val vendedor = response.body()
                    val urlImage = vendedor?.imagem_perfil
                    val nome = vendedor?.nome_vendedor
                    val telefone = vendedor?.telefone
                    binding.run {
                        tvNome.text = vendedor?.nome_vendedor

                        Glide.with(sivFoto.context)
                            .load(urlImage)
                            .into(binding.sivFoto)
                        tvNome.setText(nome)
                        btnWhatsapp.setOnClickListener {
                            abrirWhatsApp(telefone)
                        }

                    }
                } else {
                    Toast.makeText(
                        this@TelaVendedorActivity,
                        "Vendedor não encontrado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("TelaVendedorActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@TelaVendedorActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {

            }
        }
    }
    private fun buscarAvaliacoes(idUsuario: Int) {

        lifecycleScope.launch {
            try {

                val response: Response<List<AvaliacaoResponse>> = RetrofitClient.api.buscarAvaliacoesUsuario(idUsuario)

                if (response.isSuccessful) {
                    val listaAvaliacoes = response.body()

                    if (!listaAvaliacoes.isNullOrEmpty()) {
                        avaliacaoAdapter.submitList(listaAvaliacoes)
                    } else {
                        // API retornou 204 No Content (Usuário não tem avaliações)
                        Toast.makeText(this@TelaVendedorActivity, "Este usuário ainda não possui avaliações.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@TelaVendedorActivity, "Erro ao buscar avaliações: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                // Trata erros de rede (Sem internet, timeout, etc)

                Toast.makeText(this@TelaVendedorActivity, "Falha na conexão: ${e.message}",
                    Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun configurarRecyclerViewAvaliacao() {
        avaliacaoAdapter = AvaliacaoAdapter()
        binding.rvComentarios.apply {
            // O layout manager já estava no seu XML, mas é boa prática garantir aqui
            layoutManager = LinearLayoutManager(this@TelaVendedorActivity, LinearLayoutManager.VERTICAL, false)
            adapter = avaliacaoAdapter
        }
    }
    private fun configurarRecyclerView() {
        livroAdapter = LivroAdapter()
        livroAdapter.itemClickLivro = {posicao: Int ->
            val livroSelecionado = livroAdapter.currentList[posicao]
            val intent = Intent(this@TelaVendedorActivity, DetalheLivroActivity::class.java)
            intent.putExtra("LIVRO_SELECIONADO", livroSelecionado)
            startActivity(intent)
        }
        binding.rvLivrosVendidos.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvLivrosVendidos.adapter = livroAdapter
    }
    private fun buscarLivrosIdUsuario(id: IdUsuarioRequest) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.pesquisarId(id)

                if (response.isSuccessful) {
                    val listaDeLivros = response.body()

                    if (listaDeLivros != null) {
                        // Envia a lista para o adapter
                        livroAdapter.submitList(listaDeLivros)
                    } else {
                        Toast.makeText(
                            this@TelaVendedorActivity,
                            "Nenhum livro encontrado.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@TelaVendedorActivity,
                        "Livro não encontrado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@TelaVendedorActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {

            }
        }

    }
    private fun abrirWhatsApp(telefone: String?) {
        if (telefone.isNullOrBlank()) {
            Toast.makeText(this, "Telefone do vendedor não disponível", Toast.LENGTH_SHORT).show()
            return
        }

        // 1. Remove tudo que não for número (parênteses, traços, espaços, sinal de +)
        var numeroLimpo = telefone.replace(Regex("[^0-9]"), "")

        if (numeroLimpo.isBlank()) {
            Toast.makeText(this, "Número de telefone inválido", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Se o número tiver 10 ou 11 dígitos (DDD + Número), adiciona o DDI 55
        if (numeroLimpo.length == 10 || numeroLimpo.length == 11) {
            numeroLimpo = "55$numeroLimpo"
        }

        // 3. Monta o link e abre o WhatsApp
        val mensagem = "Olá! Vi seu perfil no BookCycle e gostaria de conversar."
        val url = "https://wa.me/$numeroLimpo?text=${Uri.encode(mensagem)}"

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp não está instalado ou não foi encontrado.", Toast.LENGTH_SHORT).show()
        }
    }
}