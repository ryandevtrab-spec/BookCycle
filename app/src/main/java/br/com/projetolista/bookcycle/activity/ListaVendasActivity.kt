package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.R
import br.com.projetolista.bookcycle.adapter.PedidoAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.databinding.ActivityListaVendasBinding
import kotlinx.coroutines.launch

class ListaVendasActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityListaVendasBinding.inflate(layoutInflater)
    }
    private lateinit var adapter: PedidoAdapter
    private val idUsuarioLogado: Int by lazy {
        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        sharedPreference.getInt("CH_ID", -1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        //----------------------------VOLTAR--------------------------------------------------------
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        binding.sivNotificacao.setOnClickListener {
            val intent = Intent(this@ListaVendasActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------

        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@ListaVendasActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@ListaVendasActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivVender.setOnClickListener {
            val intent  = Intent(this@ListaVendasActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        configurarRecyclerView()

        if (idUsuarioLogado != -1) {
            buscarVendas(idUsuarioLogado)
        } else {
            exibirMensagemErro("Usuário não está logado.")
        }
    }
    private fun configurarRecyclerView() {
        adapter = PedidoAdapter()

        // Declaração única e correta do clique
        adapter.itemClickPedido = { posicao ->
            val vendaClicada = adapter.currentList[posicao]

            val intent = Intent(this@ListaVendasActivity, DetalheVendaActivity::class.java)
            // Passa o ID do pedido para a próxima tela buscar os detalhes
            intent.putExtra("ID_PEDIDO", vendaClicada.idPedido)
            startActivity(intent)
            finish()
        }

        binding.rvVendas.layoutManager = LinearLayoutManager(this)
        binding.rvVendas.adapter = adapter
    }
    private fun buscarVendas(idUsuario: Int) {
        lifecycleScope.launch {
            try {
                // Aqui chamamos o novo endpoint: buscarMinhasVendas
                val response = RetrofitClient.api.buscarMinhasVendas(idUsuario)


                if (response.isSuccessful && response.body() != null) {
                    val listaDeVendas = response.body()!!

                    if (listaDeVendas.isEmpty()) {
                        exibirMensagemErro("Você ainda não realizou nenhuma venda.")
                    }

                    // O Adapter se encarrega de desenhar a lista na tela
                    adapter.submitList(listaDeVendas)

                } else {
                    exibirMensagemErro("Erro ao carregar vendas. Código: ${response.code()}")
                }

            } catch (e: Exception) {
                exibirMensagemErro("Falha na comunicação com o servidor.")
                e.printStackTrace()
            }
        }
    }

    private fun exibirMensagemErro(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }
}