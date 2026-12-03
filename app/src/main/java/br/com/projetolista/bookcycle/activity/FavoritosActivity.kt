package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import br.com.projetolista.bookcycle.adapter.FavoritoAdapter
import br.com.projetolista.bookcycle.adapter.LivroAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.FavoritoRequest
import br.com.projetolista.bookcycle.apiConsume.request.IdUsuarioRequest
import br.com.projetolista.bookcycle.apiConsume.request.ListaFavoritosRequest
import br.com.projetolista.bookcycle.databinding.ActivityFavoritosBinding
import kotlinx.coroutines.launch

class FavoritosActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityFavoritosBinding.inflate(layoutInflater)
    }
    private lateinit var favoritoAdapter: FavoritoAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        //------------------------------------------------------------------------------------------
        //----------------------------VOLTAR--------------------------------------------------------
        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@FavoritosActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------
        binding.ivVender.setOnClickListener {
            val intent = Intent(this@FavoritosActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@FavoritosActivity, MainActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        configurarRecyclerView()
        //---------------------------eventos--de-click----------------------------------------------
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        //------------------------------------------------------------------------------------------

        binding.sivNotificacao.setOnClickListener {
            intent = Intent(this@FavoritosActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val preferencias = getSharedPreferences(
            "PREF_USER",
            MODE_PRIVATE
        )
        val id = preferencias.getInt("CH_ID", 0)
        val idUsuario = ListaFavoritosRequest(id)
        buscarLivrosFavoritos(idUsuario)
    }
    private fun configurarRecyclerView(){
        favoritoAdapter = FavoritoAdapter()
        favoritoAdapter.itemClickLivro = {posicao: Int ->
            val livroSelecionado = favoritoAdapter.currentList[posicao]
            val intent = Intent(this@FavoritosActivity, DetalheLivroActivity::class.java)
            intent.putExtra("LIVRO_SELECIONADO", livroSelecionado)
            startActivity(intent)
            finish()
        }
        binding.rvFavoritos.adapter = favoritoAdapter
    }
    private fun buscarLivrosFavoritos(idUsuario: ListaFavoritosRequest) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.listarFavoritos(idUsuario)

                if (response.isSuccessful) {
                    val listaDeLivros = response.body()

                    if (listaDeLivros != null) {
                        // Envia a lista para o adapter
                        favoritoAdapter.submitList(listaDeLivros)
                    } else {
                        Toast.makeText(
                            this@FavoritosActivity,
                            "Nenhum livro encontrado.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@FavoritosActivity,
                        "Livro não encontrado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@FavoritosActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {

            }
        }

    }
}