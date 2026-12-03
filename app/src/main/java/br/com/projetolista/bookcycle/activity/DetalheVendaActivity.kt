package br.com.projetolista.bookcycle.activity

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.adapter.LivroPedidoAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.databinding.ActivityDetalheVendaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
import android.text.InputFilter
import android.text.InputType
import android.widget.EditText
import br.com.projetolista.bookcycle.apiConsume.request.EntregaRequestDto
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetalheVendaActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityDetalheVendaBinding.inflate(layoutInflater)
    }

    private lateinit var adapterLivros: LivroPedidoAdapter

    private val idPedido: Int by lazy {
        intent.getIntExtra("ID_PEDIDO", -1)
    }
    private var idCliente: Int = 0

    private val idVendedorLogado: Int by lazy {
        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        sharedPreference.getInt("CH_ID", -1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        //------------------------------------------------------------------------------------------
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        configurarRecyclerView()
        //------------------------------------------------------------------------------------------
        if (idPedido != -1 && idVendedorLogado != -1) {
            buscarDetalhesVenda(idPedido)
        } else {
            exibirMensagemErro("Erro ao recuperar os dados.")
            finish()
        }
        //------------------------------------------------------------------------------------------
        // Ações dos botões
        binding.btnAceitar.setOnClickListener {
            confirmarAcao("aceitar", "Deseja realmente aceitar este pedido?") {
                processarPedido("aceitar")
            }
        }
        //------------------------------------------------------------------------------------------
        binding.btnRecusar.setOnClickListener {
            confirmarAcao("recusar", "Deseja recusar esta venda? O cliente será notificado.") {
                processarPedido("recusar")
            }
        }
        binding.btnCliente.setOnClickListener {
            val intent = Intent(this@DetalheVendaActivity, TelaVendedorActivity::class.java)
            intent.putExtra("VENDEDOR_SELECIONADO", idCliente)
            startActivity(intent)
        }
        binding.ivSuporte.setOnClickListener {
            binding.ivSuporte.setOnClickListener {
                val intent = Intent(this@DetalheVendaActivity, ChamadoActivity::class.java)
                    .putExtra("ID_PEDIDO",idPedido)
                startActivity(intent)
            }
        }
    }


    private fun configurarRecyclerView() {
        adapterLivros = LivroPedidoAdapter{livroClicado->
            val textoStatusAtual = binding.tvStatus.text.toString().uppercase()
            if (textoStatusAtual.contains("AVALIADO") || textoStatusAtual.contains("PAGO") || textoStatusAtual.contains("ENTREGUE")) {

            }else{
                buscarLivroCompletoNaApi(livroClicado.idLivro)
            }
        }
        binding.rvLivros.layoutManager = LinearLayoutManager(this)
        binding.rvLivros.adapter = adapterLivros
    }
    private fun buscarLivroCompletoNaApi(idLivro: Int) {

        // Se você tiver um layout de carregamento (progressBar), mostre-o aqui!
        // exibirCarregamento(true)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.buscarLivroPorId(idLivro)

                if (response.isSuccessful) {
                    // exibirCarregamento(false)

                    val livroModeloCompleto = response.body()

                    if (livroModeloCompleto != null) {
                        // Agora sim, com o modelo COMPLETO em mãos, abrimos a tela de detalhes
                        val intent = Intent(this@DetalheVendaActivity, DetalheLivroActivity::class.java)
                        intent.putExtra("LIVRO_SELECIONADO", livroModeloCompleto)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@DetalheVendaActivity, "Dados do livro não encontrados.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // exibirCarregamento(false)
                    Toast.makeText(this@DetalheVendaActivity, "Erro ao buscar detalhes do livro: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                // exibirCarregamento(false)
                Toast.makeText(this@DetalheVendaActivity, "Erro de conexão: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun buscarDetalhesVenda(id: Int) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.buscarPedidoPorId(id)

                if (response.isSuccessful && response.body() != null) {
                    preencherTela(response.body()!!)
                } else {
                    // Aqui vai imprimir no Logcat (filtre por "DetalheVenda") o código do erro (ex: 404, 500)
                    Log.e("DetalheVenda", "Erro na API. Código: ${response.code()} - Corpo: ${response.errorBody()?.string()}")
                    exibirMensagemErro("Erro ao carregar os detalhes. Código: ${response.code()}")
                }
            } catch (e: Exception) {
                // Aqui vai imprimir no Logcat se o Retrofit não conseguiu converter o JSON ou se a internet caiu
                Log.e("DetalheVenda", "Exception (Falha Retrofit): ${e.message}", e)
                exibirMensagemErro("Falha na conexão com o servidor ou conversão de dados.")
            }
        }
    }
    // Lembre-se de adicionar este import no topo do arquivo:
// import java.util.Date

    private fun preencherTela(venda: br.com.projetolista.bookcycle.apiConsume.response.PedidoDtoResponse) {
        val statusOriginal = venda.statusPedido?.trim() ?: "Indisponível"
        idCliente = venda.idCliente
        // Verifica se a venda ainda está em aberto (Pendente ou Pagamento Pendente)
        val podeExpirar = statusOriginal.equals("PENDENTE", ignoreCase = true) ||
                statusOriginal.equals("PAGAMENTO PENDENTE", ignoreCase = true)

        // Se puder expirar e a data/hora já tiverem passado, atualiza no servidor e na tela
        val status = if (podeExpirar && isPedidoExpirado(venda.endereco?.dataEntrega, venda.endereco?.horaEntrega)) {
            notificarExpiracaoNoServidor(venda.idPedido)
            "EXPIRADO"
        } else {
            statusOriginal
        }

        binding.tvIdPedido.text = "Pedido #${venda.idPedido}"
        binding.tvStatus.text = "Status: $status"

        // Endereço, Data e Hora
        if (venda.endereco != null) {
            val end = venda.endereco
            binding.tvEndereco.text = "${end.rua}, ${end.numero} - ${end.bairro}\n${end.cidade} - ${end.estado}\nCEP: ${end.cep}"

            // 1. Formatar a DATA para dd/MM/yyyy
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

            // 2. Formatar a HORA (Horas e Minutos)
            var horaFormatada = "Hora a combinar"
            if (!end.horaEntrega.isNullOrEmpty()) {
                val partes = end.horaEntrega.split(":")
                horaFormatada = if (partes.size >= 2) {
                    "${partes[0]}:${partes[1]}"
                } else {
                    end.horaEntrega
                }
            }

            binding.tvDataHora.text = "$dataFormatada às $horaFormatada"

        } else {
            binding.tvEndereco.text = "Endereço não informado"
            binding.tvDataHora.text = "Data e hora não informadas"
        }

        // Passa a lista de livros pro Adapter
        adapterLivros.submitList(venda.livros)

        binding.run {
            when {
                status.equals("PENDENTE", ignoreCase = true) -> {
                    btnAceitar.visibility = View.VISIBLE
                    btnRecusar.visibility = View.VISIBLE
                    btnConfirmarEntrega.visibility = View.GONE
                }
                status.equals("PAGAMENTO PENDENTE", ignoreCase = true) -> {
                    btnAceitar.visibility = View.GONE
                    btnRecusar.visibility = View.GONE
                    btnConfirmarEntrega.visibility = View.GONE
                }
                status.equals("PAGO", ignoreCase = true) -> {
                    btnAceitar.visibility = View.GONE
                    btnRecusar.visibility = View.GONE
                    btnConfirmarEntrega.visibility = View.VISIBLE
                }
                status.equals("ENTREGUE", ignoreCase = true) ||
                        status.equals("CANCELADO", ignoreCase = true) ||
                        status.equals("EXPIRADO", ignoreCase = true) -> {
                    // Esconde todos os botões para pedidos finalizados, cancelados ou expirados
                    btnAceitar.visibility = View.GONE
                    btnRecusar.visibility = View.GONE
                    btnConfirmarEntrega.visibility = View.GONE
                }
                else -> {
                    btnAceitar.visibility = View.GONE
                    btnRecusar.visibility = View.GONE
                    btnConfirmarEntrega.visibility = View.GONE
                }
            }
        }

        // Ação de clique do botão Confirmar Entrega
        binding.btnConfirmarEntrega.setOnClickListener {
            pedirTexto(this)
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
            Log.e("DetalheVenda", "Erro ao verificar expiração: ${e.message}")
            false
        }
    }

    private fun notificarExpiracaoNoServidor(idPedido: Int) {
        if (idVendedorLogado == -1) return

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.expirarPedido(idPedido, idVendedorLogado)
                }

                if (response.isSuccessful) {
                    Log.d("DetalheVenda", "Venda expirada com sucesso no servidor.")
                } else {
                    Log.e("DetalheVenda", "Erro ao expirar venda na API. Código: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("DetalheVenda", "Falha de conexão ao expirar venda: ${e.message}", e)
            }
        }
    }
    fun pedirTexto(context: Context) {
        val input = EditText(context).apply {
            // Sugere teclado em maiúsculo
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS

            // Força visualmente que tudo digitado ou colado vire MAIÚSCULO na hora
            filters = arrayOf(
                InputFilter.AllCaps(),
                InputFilter.LengthFilter(5)
            )
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Confirmar entrega")
            .setMessage("Digite o código fornecido pelo cliente:")
            .setView(input)
            .setPositiveButton("confirmar") { _, _ ->
                val textoDigitado = input.text.toString().uppercase()
                if(textoDigitado.length == 5){
                    val request = EntregaRequestDto(idPedido,textoDigitado)
                    confirmarEntrega(request)
                }

                if (textoDigitado.isBlank()){
                    Toast.makeText(this@DetalheVendaActivity,"Digite algum valor", Toast.LENGTH_LONG).show()
                }else if (textoDigitado.length < 5){
                    Toast.makeText(this@DetalheVendaActivity,"Digite a chave completa", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarAcao(acao: String, mensagem: String, acaoConfirmada: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(acao.replaceFirstChar { it.uppercase() } + " Pedido")
            .setMessage(mensagem)
            .setPositiveButton("Sim") { _, _ -> acaoConfirmada() }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    private fun confirmarEntrega(chave: EntregaRequestDto) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.confirmarEntrega(chave)
                }

                // isSuccessful verifica se a API retornou código 200 a 299 (Sucesso)
                if (response.isSuccessful) {
                    AlertDialog.Builder(this@DetalheVendaActivity)
                        .setTitle("Entrega Confirmada!!")
                        .setMessage("O seu valor será liberado!!")
                        .setPositiveButton("OK") { _, _ ->
                            finish()
                        }
                        .show() //
                } else {
                    // Cai aqui se a API retornar erro (ex: 400 Chave Inválida, 404, 500)
                    Toast.makeText(
                        this@DetalheVendaActivity,
                        "Erro ao confirmar entrega: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                // Cai aqui se o servidor estiver fora do ar ou sem internet
                Toast.makeText(
                    this@DetalheVendaActivity,
                    "Falha na comunicação: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Chama a API de aceitar ou recusar
    private fun processarPedido(acao: String) {
        // Você pode ativar um layoutCarregamento aqui, como fez no criar pedido
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (acao == "aceitar") {
                        RetrofitClient.api.aceitarPedido(idPedido, idVendedorLogado)
                    } else {
                        RetrofitClient.api.recusarPedido(idPedido, idVendedorLogado)
                    }
                }

                if (response.isSuccessful) {
                    val msg = if (acao == "aceitar") "Pedido aceito com sucesso!" else "Pedido recusado."
                    Toast.makeText(this@DetalheVendaActivity, msg, Toast.LENGTH_SHORT).show()

                    // Opcional: Atualizar a tela ou voltar para a lista
                    finish()
                } else {
                    exibirMensagemErro("Não foi possível $acao o pedido.")
                }
            } catch (e: Exception) {
                exibirMensagemErro("Erro de conexão ao tentar $acao o pedido.")
            }
        }
    }

    private fun exibirMensagemErro(mensagem: String) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
    }
}