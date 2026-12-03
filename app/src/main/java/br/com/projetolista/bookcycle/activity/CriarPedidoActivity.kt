package br.com.projetolista.bookcycle.activity

import android.app.AlertDialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.CepRequest
import br.com.projetolista.bookcycle.apiConsume.request.PedidoRequest
import br.com.projetolista.bookcycle.databinding.ActivityCriarPedidoBinding
import kotlinx.coroutines.launch
import java.util.Calendar

class CriarPedidoActivity : AppCompatActivity() {

    private val idUsuarioLogado: Int by lazy {
        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        sharedPreference.getInt("CH_ID", -1)
    }
    // Recuperando a lista de IDs enviada pela Intent da DetalheLivroActivity
    private val idsLivrosCarrinho: List<Int> by lazy {
        intent.getIntegerArrayListExtra("IDS_LIVROS")?.toList() ?: emptyList()
    }
    private var dataFormatadaApi: String = ""
    private var horaFormatadaApi: String = ""

    private val binding by lazy {
        ActivityCriarPedidoBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        //------------------------------------------------------------------------------------------
        binding.tieCep.addTextChangedListener(
            object : TextWatcher {
                private var isAtualizando = false

                override fun afterTextChanged(cep: Editable?) {
                    if (isAtualizando) return

                    // Remove o traço para aplicar a máscara corretamente
                    val cepSemMascara = cep.toString().replace("-", "")

                    val cepComMascara = aplicarMascaraCep(cepSemMascara)

                    isAtualizando = true
                    binding.tieCep.setText(cepComMascara)
                    binding.tieCep.setSelection(cepComMascara.length)
                    isAtualizando = false
                    if (cepComMascara.length == 9) {
                        buscarEnderecoPorCep(cepSemMascara) // Envia sem máscara
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            }
        )
        //------------------------------------------------------------------------------------------
        //----------------------------VOLTAR--------------------------------------------------------
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------

        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@CriarPedidoActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@CriarPedidoActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivVender.setOnClickListener {
            val intent  = Intent(this@CriarPedidoActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //------------------------------------------------------------------------------------------
        binding.sivNotificacao.setOnClickListener {
            intent = Intent(this@CriarPedidoActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
        // Abre o calendário ao clicar no campo de Data
        binding.etDataEntrega.setOnClickListener {
            abrirDatePicker()
        }

        // Abre o relógio ao clicar no campo de Hora
        binding.etHoraEntrega.setOnClickListener {
            abrirTimePicker()
        }

        // Ação do botão de confirmar pedido
        binding.btnConfirmar.setOnClickListener {
            if (validarCampos()) {
                AlertDialog.Builder(this@CriarPedidoActivity)
                    .setTitle("Finalizar?")
                    .setMessage("Deseja confirmar o seu pedido?")
                    .setPositiveButton("Sim") { dialog, _ ->
                        fazerChamadaApi()
                    }.setNegativeButton("cancelar",null)
                    .show()
            }
        }
    }
    private fun aplicarMascaraCep(cep: String): String {
        return when {
            cep.length <= 5 -> cep
            else -> {
                "${cep.substring(0, 5)}-${cep.substring(5)}"
            }
        }
    }
    private fun fazerChamadaApi() {
        exibirCarregamento(true)

        lifecycleScope.launch {
            try {
                val request = criarRequestDoFormulario()
                val response = RetrofitClient.api.criarPedido(request)

                if (response.isSuccessful) {
                    val result = response.body()
                    binding.btnConfirmar.isEnabled = false
                    if (result != null) {
                        AlertDialog.Builder(this@CriarPedidoActivity)
                            .setTitle("Pedido criado com sucesso!")
                            .setMessage("Você pode acompanhar o seu pedido em Meus Pedidos")
                            .setCancelable(false)
                            .setPositiveButton("Meus Pedidos") { dialog, _ ->
                                val intent = Intent(this@CriarPedidoActivity, ListaPedidosActivity::class.java)
                                startActivity(intent)
                                finish() // Fecha a tela DEPOIS de ir para a lista de pedidos
                            }
                            .setNegativeButton("Ok") { dialog, _ ->
                                finish()
                            }
                            .show()

                    }
                } else {
                    exibirCarregamento(false)
                    Toast.makeText(
                        this@CriarPedidoActivity,
                        "Erro ao criar o pedido.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                exibirCarregamento(false)
                Toast.makeText(
                    this@CriarPedidoActivity,
                    "Erro ao criar pedido. Verifique sua conexão.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun abrirDatePicker() {
        val calendario = Calendar.getInstance()
        val ano = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(this, { _, year, monthOfYear, dayOfMonth ->
            // Formatando para enviar na API: "YYYY-MM-DD"
            dataFormatadaApi = String.format("%04d-%02d-%02d", year, monthOfYear + 1, dayOfMonth)

            // Formatando para exibir na tela para o usuário: "DD/MM/YYYY"
            val dataTela = String.format("%02d/%02d/%04d", dayOfMonth, monthOfYear + 1, year)
            binding.etDataEntrega.setText(dataTela)

        }, ano, mes, dia)

        // Impede que o usuário escolha uma data no passado (opcional, mas recomendado)
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    private fun abrirTimePicker() {
        val calendario = Calendar.getInstance()
        val hora = calendario.get(Calendar.HOUR_OF_DAY)
        val minuto = calendario.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(this, { _, hourOfDay, minute ->
            // Formatando para enviar na API: "HH:mm:ss" (segundos zerados)
            horaFormatadaApi = String.format("%02d:%02d:00", hourOfDay, minute)

            // Formatando para exibir na tela: "HH:mm"
            val horaTela = String.format("%02d:%02d", hourOfDay, minute)
            binding.etHoraEntrega.setText(horaTela)

        }, hora, minuto, true) // true ativa o formato 24h

        timePickerDialog.show()
    }

    private fun criarRequestDoFormulario(): PedidoRequest {
        return PedidoRequest(
            idUsuario = idUsuarioLogado,
            idLivros = idsLivrosCarrinho,
            cep = binding.tieCep.text.toString().trim(),
            rua = binding.tieRua.text.toString().trim(),
            numero = binding.tieNumero.text.toString().trim(),
            bairro = binding.tieBairro.text.toString().trim(),
            cidade = binding.tieCidade.text.toString().trim(),
            estado = binding.tieEstado.text.toString().trim().uppercase(),
            dataEntrega = dataFormatadaApi,
            horaEntrega = horaFormatadaApi
        )
    }

    private fun validarCampos(): Boolean {
        if (binding.tieCep.text.isNullOrEmpty() ||
            binding.tieRua.text.isNullOrEmpty() ||
            binding.tieNumero.text.isNullOrEmpty() ||
            binding.tieBairro.text.isNullOrEmpty() ||
            binding.tieCidade.text.isNullOrEmpty() ||
            binding.tieEstado.text.isNullOrEmpty()) {
            Toast.makeText(this, "Por favor, preencha todos os campos do endereço.", Toast.LENGTH_SHORT).show()
            return false
        }

        if (dataFormatadaApi.isEmpty() || horaFormatadaApi.isEmpty()) {
            Toast.makeText(this, "Por favor, selecione a data e hora de entrega.", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun buscarEnderecoPorCep(cep: String) {
        lifecycleScope.launch {
            exibirCarregamento(true)
            try {
                val request = CepRequest(cep)
                val response = RetrofitClient.api.consultarCep(request)

                if (response.isSuccessful) {
                    exibirCarregamento(false)
                    val endereco = response.body()

                    if (endereco != null) {
                        binding.tieRua.setText(endereco.rua ?: "")
                        binding.tieCidade.setText(endereco.cidade ?: "")
                        binding.tieEstado.setText(endereco.estado ?: "")
                        binding.tieBairro.setText(endereco.bairro ?: "")
                        binding.tieNumero.requestFocus()
                    }
                } else {
                    exibirCarregamento(false)
                    android.widget.Toast.makeText(
                        this@CriarPedidoActivity,
                        "CEP não encontrado.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                android.widget.Toast.makeText(
                    this@CriarPedidoActivity,
                    "Erro ao buscar CEP. Verifique sua conexão.",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    private fun exibirCarregamento(exibir: Boolean) {
        if (exibir) {
            binding.layoutCarregamento.visibility = View.VISIBLE
            binding.btnConfirmar.isEnabled = false
        } else {
            binding.layoutCarregamento.visibility = View.GONE
            binding.btnConfirmar.isEnabled = true
        }
    }
}