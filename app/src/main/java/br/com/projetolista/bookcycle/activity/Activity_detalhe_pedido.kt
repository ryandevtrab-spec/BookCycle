package br.com.projetolista.bookcycle.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.adapter.LivroPedidoAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.response.PedidoDtoResponse
import br.com.projetolista.bookcycle.databinding.ActivityDetalhePedidoBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Activity_detalhe_pedido : AppCompatActivity() {

    private val binding by lazy {
        ActivityDetalhePedidoBinding.inflate(layoutInflater)
    }

    private lateinit var adapterLivros: LivroPedidoAdapter

    private val idPedido: Int by lazy {
        intent.getIntExtra("ID_PEDIDO", -1)
    }
    private var idVendedor: Int = 0

    // Caso precise enviar o ID do cliente logado na hora de cancelar o pedido
    private val idClienteLogado: Int by lazy {
        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        sharedPreference.getInt("CH_ID", -1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        //------------------------------------------------------------------------------------------
        binding.ivVoltar.setOnClickListener { finish() }

        configurarRecyclerView()
        //------------------------------------------------------------------------------------------
        binding.ivSuporte.setOnClickListener {
            val intent = Intent(this@Activity_detalhe_pedido, ChamadoActivity::class.java)
                .putExtra("ID_PEDIDO",idPedido)
            startActivity(intent)
        }

        //------------------------------------------------------------------------------------------
        if (idPedido != -1) {
            buscarDetalhesPedido(idPedido)
        } else {
            exibirMensagemErro("Erro ao recuperar os dados do pedido.")
            finish()
        }
        //------------------------------------------------------------------------------------------
        // Ações dos botões
        binding.btnCancelar.setOnClickListener {
            confirmarAcao("cancelar", "Deseja realmente cancelar este pedido?") {
                processarAcaoPedido("cancelar")
            }
        }

        binding.btnPagamento.setOnClickListener {
            Toast.makeText(this, "Redirecionando para pagamento...", Toast.LENGTH_SHORT).show()

            val intent = Intent(this@Activity_detalhe_pedido, PagamentoActivity::class.java)
            intent.putExtra("ID_PEDIDO", idPedido)
            startActivity(intent)
            finish()
        }
        binding.btnVendedor.setOnClickListener {
            val intent = Intent(this@Activity_detalhe_pedido, TelaVendedorActivity::class.java)
            intent.putExtra("VENDEDOR_SELECIONADO", idVendedor)
            startActivity(intent)
        }
    }

    private fun configurarRecyclerView() {
        adapterLivros = LivroPedidoAdapter { livroClicado ->

            // Pega o texto atual que está na tela (ex: "Status: CANCELADO")
            val textoStatusAtual = binding.tvStatus.text.toString().uppercase()

            // Verifica se a string contém as palavras que bloqueiam o clique
            if (textoStatusAtual.contains("AVALIADO") || textoStatusAtual.contains("PAGO") || textoStatusAtual.contains("ENTREGUE")) {

            } else {
                // Se não estiver cancelado nem expirado, prossegue com a busca e abre a tela
                buscarLivroCompletoNaApi(livroClicado.idLivro)
            }
        }

        binding.rvLivros.layoutManager = LinearLayoutManager(this)
        binding.rvLivros.adapter = adapterLivros
    }
    private fun buscarLivroCompletoNaApi(idLivro: Int) {
        exibirCarregamento(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.buscarLivroPorId(idLivro)

                if (response.isSuccessful) {
                    exibirCarregamento(false)

                    val livroModeloCompleto = response.body()

                    if (livroModeloCompleto != null) {
                        // Agora sim, com o modelo COMPLETO em mãos, abrimos a tela de detalhes
                        val intent = Intent(this@Activity_detalhe_pedido, DetalheLivroActivity::class.java)
                        intent.putExtra("LIVRO_SELECIONADO", livroModeloCompleto)
                        startActivity(intent)
                    } else {
                        exibirCarregamento(false)
                        Toast.makeText(this@Activity_detalhe_pedido, "Dados do livro não encontrados.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    exibirCarregamento(false)
                    Toast.makeText(this@Activity_detalhe_pedido, "Erro ao buscar detalhes do livro: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                Toast.makeText(this@Activity_detalhe_pedido, "Erro de conexão: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun buscarDetalhesPedido(id: Int) {
        exibirCarregamento(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.buscarPedidoPorId(id)

                if (response.isSuccessful && response.body() != null) {
                    preencherTela(response.body()!!)
                    exibirCarregamento(false)
                } else {
                    Log.e("DetalhePedido", "Erro na API. Código: ${response.code()} Corpo: ${response.errorBody()?.string()}")
                    exibirMensagemErro("Erro ao carregar os detalhes. Código: ${response.code()}")
                    exibirCarregamento(false)
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                Log.e("DetalhePedido", "Exception (Falha Retrofit): ${e.message}", e)
                exibirMensagemErro("Falha na conexão com o servidor ou conversão de dados.")
            }
        }
    }

    // Certifique-se de ter este import no topo do seu arquivo:
// import java.util.Date

    private fun preencherTela(pedido: PedidoDtoResponse) {
        val statusOriginal = pedido.statusPedido?.trim() ?: "Indisponível"
        idVendedor = pedido.idVendedor
        // Verifica se o pedido ainda está em aberto para poder expirar
        val podeExpirar = statusOriginal.equals("PENDENTE", ignoreCase = true) ||
                statusOriginal.equals("PAGAMENTO PENDENTE", ignoreCase = true)

        // Atualiza o status para EXPIRADO caso a data e hora já tenham passado
        val status = if (podeExpirar && isPedidoExpirado(pedido.endereco?.dataEntrega, pedido.endereco?.horaEntrega)) {
            notificarExpiracaoNoServidor(pedido.idPedido)
            "EXPIRADO"
        } else {
            statusOriginal
        }

        binding.tvIdPedido.text = "Pedido #${pedido.idPedido}"
        binding.tvStatus.text = "Status: $status"

        // Formatação de Endereço, Data e Hora
        if (pedido.endereco != null) {
            val end = pedido.endereco

            binding.tvEndereco.text = "${end.rua}, ${end.numero} - ${end.bairro}\n${end.cidade} - ${end.estado}\nCEP: ${end.cep}"

            var dataFormatada = "Data a combinar"
            if (!end.dataEntrega.isNullOrEmpty()) {
                try {
                    val formatoEntrada = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val formatoSaida = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val dataParseada = formatoEntrada.parse(end.dataEntrega)
                    if (dataParseada != null) {
                        dataFormatada = formatoSaida.format(dataParseada)
                    }
                } catch (e: Exception) {
                    dataFormatada = end.dataEntrega
                }
            }

            var horaFormatada = "Hora a combinar"
            if (!end.horaEntrega.isNullOrEmpty()) {
                val partes = end.horaEntrega.split(":")
                horaFormatada = if (partes.size >= 2) "${partes[0]}:${partes[1]}" else end.horaEntrega
            }
            binding.tvDataHora.text = "$dataFormatada às $horaFormatada"

        } else {
            binding.tvEndereco.text = "Endereço não informado"
            binding.tvDataHora.text = "Data e hora não informadas"
        }

        // Passa a lista de livros pro Adapter
        adapterLivros.submitList(pedido.livros)

        binding.btnAvaliar.setOnClickListener {
            // Cria a Intent chamando a tela de avaliação
            val intent = Intent(this@Activity_detalhe_pedido, Activity_avaliacao::class.java).apply {
                // 1. Quem está avaliando
                putExtra("ID_REMETENTE", idClienteLogado)

                // 2. Quem está sendo avaliado
                putExtra("ID_DESTINATARIO", pedido.idVendedor)
                putExtra("NOME_VENDEDOR", pedido.nomeVendedor)
                putExtra("ID_PEDIDO",pedido.idPedido)
            }
            startActivity(intent)
            finish()
        }

        // Verifica o status e controla a visibilidade dos botões
        binding.run {
            when {
                status.equals("PENDENTE", ignoreCase = true) -> {
                    btnCancelar.visibility = View.VISIBLE
                    btnPagamento.visibility = View.GONE
                    btnAvaliar.visibility = View.GONE
                }
                status.equals("PAGAMENTO PENDENTE", ignoreCase = true) -> {
                    btnCancelar.visibility = View.VISIBLE
                    btnPagamento.visibility = View.VISIBLE
                    btnAvaliar.visibility = View.GONE
                }
                status.equals("PAGO", ignoreCase = true) -> {
                    btnCancelar.visibility = View.GONE
                    btnPagamento.visibility = View.GONE
                    btnAvaliar.visibility = View.GONE
                }
                status.equals("ENTREGUE", ignoreCase = true) -> {
                    btnAvaliar.visibility = View.VISIBLE
                    btnCancelar.visibility = View.GONE
                    btnPagamento.visibility = View.GONE
                }
                status.equals("CANCELADO", ignoreCase = true) ||
                        status.equals("EXPIRADO", ignoreCase = true) -> {
                    btnCancelar.visibility = View.GONE
                    btnPagamento.visibility = View.GONE
                    btnAvaliar.visibility = View.GONE
                }
                else -> {
                    btnCancelar.visibility = View.GONE
                    btnPagamento.visibility = View.GONE
                    btnAvaliar.visibility = View.GONE
                }
            }
        }
    }

    private fun isPedidoExpirado(dataEntrega: String?, horaEntrega: String?): Boolean {
        if (dataEntrega.isNullOrEmpty() || horaEntrega.isNullOrEmpty()) {
            return false
        }

        return try {
            val partesHora = horaEntrega.split(":")
            val horaFormatada = if (partesHora.size >= 2) {
                "${partesHora[0].padStart(2, '0')}:${partesHora[1].padStart(2, '0')}"
            } else {
                horaEntrega
            }

            val dataHoraString = "$dataEntrega $horaFormatada"
            val formato = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            formato.isLenient = false

            val dataHoraPedido = formato.parse(dataHoraString)
            val dataHoraAtual = Date()

            dataHoraPedido != null && dataHoraPedido.before(dataHoraAtual)
        } catch (e: Exception) {
            Log.e("DetalhePedido", "Erro ao verificar expiração: ${e.message}")
            false
        }
    }

    // Função genérica para criar o AlertDialog
    private fun confirmarAcao(acao: String, mensagem: String, acaoConfirmada: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(acao.replaceFirstChar { it.uppercase() } + " Pedido")
            .setMessage(mensagem)
            .setPositiveButton("Sim") { _, _ -> acaoConfirmada() }
            .setNegativeButton("Não", null)
            .show()
    }

    // Chama a API para ações como "cancelar"
    private fun processarAcaoPedido(acao: String) {
        lifecycleScope.launch {
            try {

                val response = withContext(Dispatchers.IO) {
                     RetrofitClient.api.cancelarPedido(idPedido, idClienteLogado)
                 }

                if (response.isSuccessful) {
                val msg = if (acao == "cancelar") "Pedido cancelado com sucesso!" else "Ação concluída."
                Toast.makeText(this@Activity_detalhe_pedido, msg, Toast.LENGTH_SHORT).show()
                finish()
                 } else {
                     exibirMensagemErro("Não foi possível $acao o pedido.")
                 }
            } catch (e: Exception) {
                exibirMensagemErro("Erro de conexão ao tentar $acao o pedido.")
            }
        }
    }
    private fun notificarExpiracaoNoServidor(idPedido: Int) {
        // Garante que temos um ID de usuário válido antes de chamar a API
        if (idClienteLogado == -1) return

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.expirarPedido(idPedido, idClienteLogado)
                }

                if (response.isSuccessful) {
                    Log.d("DetalhePedido", "Pedido expirado com sucesso no servidor: ${response.body()}")
                } else {
                    Log.e("DetalhePedido", "Erro ao expirar pedido na API. Código: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("DetalhePedido", "Falha de conexão ao expirar pedido: ${e.message}", e)
            }
        }
    }

    private fun exibirMensagemErro(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }
    private fun exibirCarregamento(exibir: Boolean) {
        if (exibir) {
            binding.layoutCarregamento.visibility = View.VISIBLE
        } else {
            binding.layoutCarregamento.visibility = View.GONE
        }
    }
}