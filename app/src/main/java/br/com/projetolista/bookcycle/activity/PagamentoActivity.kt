package br.com.projetolista.bookcycle.activity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import br.com.projetolista.bookcycle.R
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.NotificacaoRequest
import br.com.projetolista.bookcycle.apiConsume.request.PagamentoRequest
import br.com.projetolista.bookcycle.databinding.ActivityPagamentoBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

class PagamentoActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityPagamentoBinding.inflate(layoutInflater)
    }
    private val idPedido: Int by lazy {
        intent.getIntExtra("ID_PEDIDO", -1)
    }
    private val idUsuarioLogado: Int by lazy {
        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        sharedPreference.getInt("CH_ID", -1)
    }

    private var metodoSelecionado: String? = null
    private var parcelasSelecionadas: Int = 1
    private var valorTotalPedido: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        binding.ivVoltar.setOnClickListener { finish() }

        configurarSelecaoPagamento()
        configurarCopiaPix()
        configurarBotaoConfirmar()

        // Busca o valor total da API se o idPedido for válido
        if (idPedido != -1) {
            buscarValorTotal(idPedido)
        } else {
            Toast.makeText(this, "Erro: ID do pedido inválido", Toast.LENGTH_SHORT).show()
        }
        binding.sivNotificacao.setOnClickListener {
            intent = Intent(this@PagamentoActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
        binding.ivVender.setOnClickListener {
            val intent = Intent(this@PagamentoActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@PagamentoActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@PagamentoActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
    }

    private fun buscarValorTotal(id: Int) {
        // Inicia uma coroutine atrelada ao ciclo de vida da Activity
        lifecycleScope.launch {
            try {
                // Faz a chamada de rede em uma thread secundária (IO)
                val response = withContext(Dispatchers.IO) {
                    // Substitua RetrofitClient.api pela sua instância do serviço Retrofit
                    RetrofitClient.api.buscarValorTotalDoPedido(id)
                }

                if (response.isSuccessful && response.body() != null) {
                    valorTotalPedido = response.body()!!
                    // Atualiza a tela com o valor buscado
                    atualizarValorEParcelas(valorTotalPedido)
                } else {
                    Toast.makeText(this@PagamentoActivity, "Erro ao buscar valor", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@PagamentoActivity, "Falha na conexão: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun atualizarValorEParcelas(valorTotalBase: Double) {
        val formatoMoeda = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

        // Inicializa o campo de total com o valor base (à vista)
        binding.tvTotal.text = formatoMoeda.format(valorTotalBase)

        val maxParcelas = 6
        val opcoesParcelas = mutableListOf<String>()

        // Defina a taxa de juros (Ex: 0.025 = 2.5% ao mês)
        val taxaJurosMensal = 0.025

        // Lista para guardarmos o valor TOTAL FINAL correspondente a cada opção do Spinner
        val valoresTotaisPorParcela = mutableListOf<Double>()

        for (i in 1..maxParcelas) {
            if (i == 1) {
                // 1x sem juros
                val textoParcela = "1x de ${formatoMoeda.format(valorTotalBase)} sem juros"
                opcoesParcelas.add(textoParcela)
                valoresTotaisPorParcela.add(valorTotalBase) // Salva o total para a parcela 1
            } else {
                // Aplica juros simples a partir de 2x
                val juros = valorTotalBase * (taxaJurosMensal * i)
                val valorTotalComJuros = valorTotalBase + juros
                val valorDaParcela = valorTotalComJuros / i

                val textoParcela = "${i}x de ${formatoMoeda.format(valorDaParcela)} com juros"
                opcoesParcelas.add(textoParcela)
                valoresTotaisPorParcela.add(valorTotalComJuros) // Salva o total para a parcela 'i'
            }
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            opcoesParcelas
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spinnerParcelas.adapter = adapter

        binding.spinnerParcelas.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                parcelasSelecionadas = position + 1

                // Recupera o valor total exato para a parcela selecionada
                val totalAtualizado = valoresTotaisPorParcela[position]

                // Atualiza o TextView do total lá no topo da tela
                binding.tvTotal.text = formatoMoeda.format(totalAtualizado)

                // Opcional: Atualiza a variável global caso você precise enviar esse valor final pro backend
                valorTotalPedido = totalAtualizado
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                parcelasSelecionadas = 1
                binding.tvTotal.text = formatoMoeda.format(valorTotalBase)
                valorTotalPedido = valorTotalBase
            }
        }
    }

    private fun configurarSelecaoPagamento() {
        val corAtiva = ContextCompat.getColor(this, R.color.VERDE_ESMERALDA)
        val corInativa = Color.parseColor("#E0E0E0")

        binding.cardPix.setOnClickListener {
            metodoSelecionado = "PIX"
            parcelasSelecionadas = 1

            binding.cardPix.strokeColor = corAtiva
            binding.cardCartao.strokeColor = corInativa

            binding.layoutAreaPix.visibility = View.VISIBLE
            binding.layoutAreaCartao.visibility = View.GONE
        }

        binding.cardCartao.setOnClickListener {
            metodoSelecionado = "CARTAO"

            binding.cardCartao.strokeColor = corAtiva
            binding.cardPix.strokeColor = corInativa

            binding.layoutAreaCartao.visibility = View.VISIBLE
            binding.layoutAreaPix.visibility = View.GONE
        }
    }

    private fun configurarCopiaPix() {
        binding.btnCopiarPix.setOnClickListener {
            val chavePix = binding.tvChavePix.text.toString()

            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Chave Pix", chavePix)
            clipboard.setPrimaryClip(clip)

            binding.btnCopiarPix.text = "Copiado!"
            Toast.makeText(this, "Chave Pix copiada!", Toast.LENGTH_SHORT).show()

            binding.btnCopiarPix.postDelayed({
                binding.btnCopiarPix.text = "Copiar"
            }, 2000)
        }
    }

    private fun configurarBotaoConfirmar() {
        binding.btnConfirmarPagamento.setOnClickListener {
            if (metodoSelecionado == null) {
                Toast.makeText(this, "Selecione uma forma de pagamento.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (idPedido == -1) {
                Toast.makeText(this, "ID do pedido inválido.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (idUsuarioLogado == -1) {
                Toast.makeText(this, "Usuário não identificado. Faça login novamente.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 1. Cria o objeto de requisição do pagamento
            val requestPagamento = PagamentoRequest(
                idPedido = idPedido,
                valor = valorTotalPedido,
                metodo = metodoSelecionado!!,
                parcela = parcelasSelecionadas
            )

            // 2. Desabilita o botão para evitar múltiplos cliques
            binding.btnConfirmarPagamento.isEnabled = false
            binding.btnConfirmarPagamento.text = "Processando..."

            // 3. Inicia a Coroutine para o fluxo completo
            lifecycleScope.launch {
                try {
                    // ETAPA A: Realiza o Pagamento
                    val responsePagamento = withContext(Dispatchers.IO) {
                        RetrofitClient.api.realizarPagamento(requestPagamento)
                    }

                    if (responsePagamento.isSuccessful) {

                        // ETAPA B: Busca o Recibo de Entrega
                        val responseRecibo = withContext(Dispatchers.IO) {
                            RetrofitClient.api.buscarReciboEntrega(idPedido)
                        }

                        if (responseRecibo.isSuccessful && responseRecibo.body() != null) {
                            // Extrai o texto da resposta (usando .string() do ResponseBody)
                            val textoRecibo = responseRecibo.body()!!.string()

                            // ETAPA C: Envia a Notificação
                            val requestNotificacao = NotificacaoRequest(
                                idRemetente = 1, // Id fixo solicitado
                                idDestinatario = idUsuarioLogado,
                                texto = textoRecibo
                            )

                            val responseNotificacao = withContext(Dispatchers.IO) {
                                RetrofitClient.api.enviarNotificacao(requestNotificacao)
                            }

                            if (responseNotificacao.isSuccessful) {
                                AlertDialog.Builder(this@PagamentoActivity)
                                    .setTitle("Pagamento Realizado!")
                                    .setMessage("As informações sobre o Pedido #{$idPedido} estão nas noticações")
                                    .setCancelable(false)
                                    .setPositiveButton("Notificações") { dialog, _ ->
                                        val intent = Intent(this@PagamentoActivity, NotificacaoActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }
                                    .setNegativeButton("Ok") { dialog, _ ->
                                        finish()
                                    }
                                    .show()


                                Toast.makeText(this@PagamentoActivity, "Pagamento realizado e recibo enviado para suas notificações!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this@PagamentoActivity, "Pagamento aprovado, mas falha ao enviar notificação.", Toast.LENGTH_LONG).show()
                            }

                        } else {
                            Toast.makeText(this@PagamentoActivity, "Pagamento aprovado, mas falha ao gerar o recibo.", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@PagamentoActivity, "Erro ao processar pagamento: ${responsePagamento.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@PagamentoActivity, "Falha na conexão: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                } finally {
                    // Reabilita o botão caso ocorra um erro e a tela não seja fechada
                    binding.btnConfirmarPagamento.isEnabled = true
                    binding.btnConfirmarPagamento.text = "Confirmar Pagamento"
                }
            }
        }
    }
}