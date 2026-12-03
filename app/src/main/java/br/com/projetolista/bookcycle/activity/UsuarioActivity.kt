package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.R
import br.com.projetolista.bookcycle.adapter.AvaliacaoAdapter
import br.com.projetolista.bookcycle.adapter.LivroAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.IdUsuarioRequest
import br.com.projetolista.bookcycle.apiConsume.response.AvaliacaoResponse
import br.com.projetolista.bookcycle.databinding.ActivityUsuarioBinding
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import retrofit2.Response

class UsuarioActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityUsuarioBinding.inflate(layoutInflater)
    }
    private lateinit var livroAdapter: LivroAdapter
    private lateinit var avaliacaoAdapter: AvaliacaoAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        carregarPerfil()
        //------------------------------------------------------------------------------------------
        //------------------------------------------------------------------------------------------
        configurarRecyclerView()
        configurarRecyclerViewAvaliacao()
        val preferencias = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        val idUsuario = preferencias.getInt("CH_ID", 0)
        val id = IdUsuarioRequest(idUsuario)
        buscarLivrosIdUsuario(id)
        buscarAvaliacoes(idUsuario)
        //------------------------------------------------------------------------------------------
        //----------------------------VOLTAR--------------------------------------------------------
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------
        binding.ivVender.setOnClickListener {
            val intent = Intent(this@UsuarioActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@UsuarioActivity, MainActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //------------------------------------------------------------------------------------------
        binding.sivNotificacao.setOnClickListener {
            intent = Intent(this@UsuarioActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }

        // 5. Opção Meus Pedidos
        binding.optionMeusPedidos.setOnClickListener {
            intent = Intent(this@UsuarioActivity, ListaPedidosActivity::class.java)
            startActivity(intent)
        }
        //Opção Minhas vendas
        binding.optionMinhasVendas.setOnClickListener {
            intent = Intent(this@UsuarioActivity, ListaVendasActivity::class.java)
            startActivity(intent)
        }
        // 7. Opção Favoritos
        binding.optionFavoritos.setOnClickListener {
            intent = Intent(this@UsuarioActivity, FavoritosActivity::class.java)
            startActivity(intent)
        }

        binding.imVoltar.setOnClickListener {
            AlertDialog.Builder(this@UsuarioActivity)
                .setTitle("LogOut")
                .setMessage("Tem certeza que deseja sair da conta?")
                .setPositiveButton("Sim") { dialog, _ ->
                    val sharedPrefence = getSharedPreferences(
                        "PREF_USER",
                        MODE_PRIVATE
                    )
                    val editor = sharedPrefence.edit()
                    editor.putInt("CH_ID",-0)
                    editor.commit()
                    intent = Intent(this@UsuarioActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()

        }


    }
    //__________________________________________________________________________________________________________
    //__________________________________________________________________________________________________________

    private fun carregarPerfil(){
        val preferencias = getSharedPreferences(
            "PREF_USER",
            MODE_PRIVATE
        )
        val urlImage = preferencias.getString("CH_IMAGEM", null)
        val nome =  preferencias.getString("CH_NOME", null)
        val texto = nome?.split(" ")
        val primeiroNome = texto?.firstOrNull()
        Glide.with(binding.imgFotoPerfil.context)
            .load(urlImage)
            .into(binding.imgFotoPerfil)
        binding.tvNomeUsuario.setText(primeiroNome)


    }
    private fun configurarRecyclerView() {
        livroAdapter = LivroAdapter()
        livroAdapter.itemClickLivro = {posicao: Int ->
            val livroSelecionado = livroAdapter.currentList[posicao]
            val intent = Intent(this@UsuarioActivity, DetalheLivroActivity::class.java)
            intent.putExtra("LIVRO_SELECIONADO", livroSelecionado)
            startActivity(intent)
        }
        binding.rvLivroUsuario.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvLivroUsuario.adapter = livroAdapter
    }
    private fun configurarRecyclerViewAvaliacao() {
        avaliacaoAdapter = AvaliacaoAdapter()
        binding.rvAvaliacao.apply {
            // O layout manager já estava no seu XML, mas é boa prática garantir aqui
            layoutManager = LinearLayoutManager(this@UsuarioActivity, LinearLayoutManager.VERTICAL, false)
            adapter = avaliacaoAdapter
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
                        }
                    }
            } catch (e: Exception) {
                // Trata erros de rede (Sem internet, timeout, etc)

                    Toast.makeText(this@UsuarioActivity, "Falha na conexão: ${e.message}",
                        Toast.LENGTH_SHORT).show()
            }
        }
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
                    }
                } else {
                    Toast.makeText(
                        this@UsuarioActivity,
                        "Livro não encontrado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@UsuarioActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {

            }
        }

    }

}