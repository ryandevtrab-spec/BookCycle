
package br.com.projetolista.bookcycle.activity // Ajuste o pacote se necessário

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.adapter.PedidoAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.databinding.ActivityListaPedidosBinding // Troque pelo nome exato do seu binding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class ListaPedidosActivity : AppCompatActivity() {
    private lateinit var adapter: PedidoAdapter
    private val binding by lazy {
        ActivityListaPedidosBinding.inflate(layoutInflater)
    }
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
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------

        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@ListaPedidosActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@ListaPedidosActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivVender.setOnClickListener {
            val intent  = Intent(this@ListaPedidosActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.sivNotificacao.setOnClickListener {
            intent = Intent(this@ListaPedidosActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //------------------------------------------------------------------------------------------
        configurarRecyclerView()

        // Verifica se o usuário está logado antes de buscar
        if (idUsuarioLogado != -1) {
            buscarPedidos(idUsuarioLogado)
        } else {
            exibirMensagemErro("Usuário não está logado.")
            // Você pode adicionar um finish() aqui ou redirecionar para a tela de login
        }

    }
    private fun configurarRecyclerView() {
        adapter = PedidoAdapter()

        adapter.itemClickPedido = { posicao ->
            val pedidoClicado = adapter.currentList[posicao]
            val intent = Intent(this@ListaPedidosActivity, Activity_detalhe_pedido::class.java)
            // Passa o ID do pedido para a próxima tela buscar os detalhes
            intent.putExtra("ID_PEDIDO", pedidoClicado.idPedido)
            startActivity(intent)
            finish()
        }

        binding.rvPedidos.layoutManager = LinearLayoutManager(this)
        binding.rvPedidos.adapter = adapter
    }
    private fun buscarPedidos(idUsuario: Int) {
        // Se você tiver um layout de carregamento, ative-o aqui
        // exibirCarregamento(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.buscarMeusPedidos(idUsuario)


                if (response.isSuccessful && response.body() != null) {
                    val listaDePedidos = response.body()!!

                    if (listaDePedidos.isEmpty()) {
                        exibirMensagemErro("Você ainda não possui pedidos.")
                    }

                    adapter.submitList(listaDePedidos)

                } else {
                    exibirMensagemErro("Erro ao carregar pedidos. Código: ${response.code()}")
                }

            } catch (e: Exception) {
                exibirMensagemErro("Falha na comunicação com o servidor.")
                e.printStackTrace()
            } finally {
                // exibirCarregamento(false)
            }
        }
    }

    private fun exibirMensagemErro(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }

}