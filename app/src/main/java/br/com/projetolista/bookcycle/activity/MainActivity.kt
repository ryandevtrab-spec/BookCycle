package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import br.com.projetolista.bookcycle.adapter.LivroAdapter
import br.com.projetolista.bookcycle.databinding.ActivityMainBinding
import br.com.projetolista.bookcycle.modelo.LivroModelo
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.GeneroLivroRequest
import br.com.projetolista.bookcycle.apiConsume.request.TituloLivroRequest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }
    private lateinit var livroAdapter: LivroAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        val preferencias = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        val nome = preferencias.getString("CH_NOME", "")
        val texto = nome?.split(" ")
        val primeiroNome = texto?.firstOrNull()
        binding.tvCliente.text = "Olá, $primeiroNome "

        binding.ivNoteficacoes.setOnClickListener {
            intent = Intent(this@MainActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------
        binding.ivVender.setOnClickListener {
            val intent = Intent(this@MainActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@MainActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@MainActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //-----------------------------pesquisar_por_titulo-----------------------------------------
        binding.btnPesquisar.setOnClickListener {
            val titulo = binding.tiePesquisa.text.toString()
            buscarLivrosTitulo(TituloLivroRequest(titulo))
        }
        //------------------------------------------------------------------------------------------
        //-----------------------------pesquisar_por_gênero-----------------------------------------
        binding.ivFantasia.setOnClickListener {
            val genero = GeneroLivroRequest("Fantasia")
            buscarLivrosGenero(genero)
        }
        binding.ivAventura.setOnClickListener {
            val genero = GeneroLivroRequest("Aventura")
            buscarLivrosGenero(genero)
        }
        binding.ivCiencia.setOnClickListener {
            val genero = GeneroLivroRequest("Ciência")
            buscarLivrosGenero(genero)
        }
        binding.ivRomance.setOnClickListener {
            val genero = GeneroLivroRequest("Romance")
            buscarLivrosGenero(genero)
        }
        binding.ivSuspense.setOnClickListener {
            val genero = GeneroLivroRequest("Suspense")
            buscarLivrosGenero(genero)
        }
        binding.ivTerror.setOnClickListener {
            val genero = GeneroLivroRequest("Terror")
            buscarLivrosGenero(genero)
        }
        binding.ivPoesia.setOnClickListener {
            val genero = GeneroLivroRequest("Poesia")
            buscarLivrosGenero(genero)
        }
        binding.ivBiografia.setOnClickListener {
            val genero = GeneroLivroRequest("Biografia")
            buscarLivrosGenero(genero)
        }
        binding.ivHistoria.setOnClickListener {
            val genero = GeneroLivroRequest("História")
            buscarLivrosGenero(genero)
        }
        //------------------------------------------------------------------------------------------
        //------------------------------------------------------------------------------------------

        configurarRecyclerView()
        buscarLivrosNaApi() // Chama a função para buscar os dados no servidor
    }

    private fun configurarRecyclerView() {
        livroAdapter = LivroAdapter()
        livroAdapter.itemClickLivro = { posicao: Int ->
            val livroSelecionado = livroAdapter.currentList[posicao]
            val intent = Intent(this@MainActivity, DetalheLivroActivity::class.java)
            intent.putExtra("LIVRO_SELECIONADO", livroSelecionado)
            startActivity(intent)
        }

        binding.rvLivro.layoutManager = GridLayoutManager(this, 2)
        binding.rvLivro.adapter = livroAdapter
    }

    private fun buscarLivrosNaApi() {
        // Exibe um ProgressBar se você tiver um na tela (opcional)
        // binding.progressBar.visibility = View.VISIBLE
        exibirCarregamento(true)
        lifecycleScope.launch {
            try {
                // Faz a requisição para a API
                val response = RetrofitClient.api.livrosFindAll()

                if (response.isSuccessful) {
                    exibirCarregamento(false)
                    val listaDeLivros = response.body()

                    if (listaDeLivros != null) {
                        // Envia a lista para o adapter
                        livroAdapter.submitList(listaDeLivros)
                    } else {
                        Toast.makeText(this@MainActivity, "Nenhum livro encontrado.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    exibirCarregamento(false)
                    Toast.makeText(this@MainActivity, "Erro ao carregar livros: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                Log.e("MainActivity", "Erro na API: ", e)
                Toast.makeText(this@MainActivity, "Erro de conexão: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                exibirCarregamento(false)
            }
        }
    }
    //----------------------------------------------------------------------------------------------
    private fun buscarLivrosGenero(genero: GeneroLivroRequest) {
        exibirCarregamento(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.pesquisarGenero(genero)

                if (response.isSuccessful) {
                    exibirCarregamento(false)
                    val listaDeLivros = response.body()

                    if (listaDeLivros != null) {
                        // Envia a lista para o adapter
                        livroAdapter.submitList(listaDeLivros)
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Nenhum livro encontrado.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    exibirCarregamento(false)
                    Toast.makeText(
                        this@MainActivity,
                        "Livro não encontrado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                Log.e("MainActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@MainActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                exibirCarregamento(false)
            }
        }

    }
    //----------------------------------------------------------------------------------------------
    private fun buscarLivrosTitulo(titulo: TituloLivroRequest) {
        exibirCarregamento(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.pesquisarTitulo(titulo)

                if (response.isSuccessful) {
                    exibirCarregamento(false)
                    val listaDeLivros = response.body()

                    if (listaDeLivros != null) {
                        // Envia a lista para o adapter
                        livroAdapter.submitList(listaDeLivros)
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Nenhum livro encontrado.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    exibirCarregamento(false)
                    Toast.makeText(
                        this@MainActivity,
                        "Livro não encontrado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                Log.e("MainActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@MainActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                exibirCarregamento(false)
            }
        }

    }
    //----------------------------------------------------------------------------------------------
    private fun exibirCarregamento(exibir: Boolean) {
        if (exibir) {
            binding.layoutCarregamento.visibility = View.VISIBLE
        } else {
            binding.layoutCarregamento.visibility = View.GONE
        }
    }
}