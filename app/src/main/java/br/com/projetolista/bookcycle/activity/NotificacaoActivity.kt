package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.com.projetolista.bookcycle.adapter.NotificacaoAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.databinding.ActivityNotificacaoBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotificacaoActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityNotificacaoBinding.inflate(layoutInflater)
    }

    private val idUsuarioLogado: Int by lazy {
        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        sharedPreference.getInt("CH_ID", -1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        configurarCliques()

        // Verifica se o usuário está logado antes de buscar
        if (idUsuarioLogado != -1) {
            buscarNotificacoes()
        } else {
            Toast.makeText(this, "Usuário não logado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun buscarNotificacoes() {
        // Exibe o layout de carregamento (que está no seu XML)
        binding.layoutCarregamento.visibility = View.VISIBLE

        lifecycleScope.launch(Dispatchers.IO) {
            try {

                val response = RetrofitClient.api.buscarNotificacoes(idUsuarioLogado)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val listaNotificacoes = response.body()

                        if (!listaNotificacoes.isNullOrEmpty()) {
                            // Popula o RecyclerView com o Adapter
                            val adapter = NotificacaoAdapter(listaNotificacoes)
                            binding.rvFavoritos.adapter = adapter
                        } else {
                            // Se a API retornar 204 No Content ou lista vazia
                            Toast.makeText(this@NotificacaoActivity, "Nenhuma notificação encontrada", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@NotificacaoActivity, "Erro no servidor: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@NotificacaoActivity, "Falha na conexão: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                // Esconde o layout de carregamento, independentemente de sucesso ou erro
                withContext(Dispatchers.Main) {
                    binding.layoutCarregamento.visibility = View.GONE
                }
            }
        }
    }

    private fun configurarCliques() {
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        binding.ivVender.setOnClickListener {
            val intent = Intent(this@NotificacaoActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@NotificacaoActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@NotificacaoActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
    }
}