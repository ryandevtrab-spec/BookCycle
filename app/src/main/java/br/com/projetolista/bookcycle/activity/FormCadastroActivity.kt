package br.com.projetolista.bookcycle.activity

import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.com.projetolista.bookcycle.databinding.ActivityFormCadastroBinding
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.Toast
import br.com.projetolista.bookcycle.apiConsume.ApiService
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.CepRequest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class FormCadastroActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityFormCadastroBinding.inflate(layoutInflater)
    }
    private var imagemUri: Uri? = null
    private val selecionarImagemLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imagemUri = it
            binding.imgFotoPerfil.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        //------------------------------------------------------------------------------------------
        val opcoes = listOf("Selecione uma opção", "Homem", "Mulher", "Prefiro não dizer", "Outro")
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            opcoes
        )
        binding.autoCompleteTextViewGenero.setAdapter(adapter)
        binding.autoCompleteTextViewGenero.setOnItemClickListener { _, _, _, _ ->
            val itemSelecionado = binding.autoCompleteTextViewGenero.text.toString()

            if (itemSelecionado != "Selecione uma opção") {
                binding.tilGenero.error = null
            }
        }
        //------------------------------------------------------------------------------------------

        binding.btnCadastrar.setOnClickListener {
            if (validarFormulario()) {

                if (imagemUri == null) {
                    Toast.makeText(this, "Selecione uma foto de perfil.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                lifecycleScope.launch {
                    exibirCarregamento(true)
                    try {
                        // 1. Imagem
                        val imagemPart = criarImagemMultipart(imagemUri!!) ?: return@launch

                        // 2. Formatar Data de Nascimento (dd/MM/yyyy -> yyyy-MM-dd)
                        val dtNascTexto = binding.tieDtNasc.text.toString().trim()
                        val formatoEntrada = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val formatoSaida = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val dataFormatada = formatoSaida.format(formatoEntrada.parse(dtNascTexto)!!)

                        // 3. Remover máscara do CPF para validação no Java
                        val cpfLimpo = binding.tieCpf.text.toString().replace(".", "").replace("-", "").trim()

                        // 4. Montar RequestBodies
                        val nomeBody = criarTextoRequestBody(binding.tieNomeCompleto.text.toString().trim())
                        val emailBody = criarTextoRequestBody(binding.tieEmail.text.toString().trim())
                        val generoBody = criarTextoRequestBody(binding.autoCompleteTextViewGenero.text.toString().trim())
                        val senhaBody = criarTextoRequestBody(binding.tieSenha.text.toString())
                        val cpfBody = criarTextoRequestBody(cpfLimpo)
                        val dataNascBody = criarTextoRequestBody(dataFormatada)
                        val telefoneBody = criarTextoRequestBody(binding.tieCelular.text.toString().trim())
                        val cepBody = criarTextoRequestBody(binding.tieCep.text.toString().trim())
                        val ruaBody = criarTextoRequestBody(binding.tieRua.text.toString().trim())
                        val numeroBody = criarTextoRequestBody(binding.tieNumero.text.toString().trim())
                        val cidadeBody = criarTextoRequestBody(binding.tieCidade.text.toString().trim())
                        val estadoBody = criarTextoRequestBody(binding.tieEstado.text.toString().trim())
                        val bairroBody = criarTextoRequestBody(binding.tieBairro.text.toString().trim())

                        // 5. Enviar para a API
                        val response = RetrofitClient.api.cadastrarPessoaFisica(
                            nomeUsuario = nomeBody,
                            email = emailBody,
                            senha = senhaBody,
                            genero = generoBody,
                            cpf = cpfBody,
                            dataNascimento = dataNascBody,
                            telefone = telefoneBody,
                            cep = cepBody,
                            rua = ruaBody,
                            numero = numeroBody,
                            bairro = bairroBody,
                            cidade = cidadeBody,
                            estado = estadoBody,
                            arquivoImagem = imagemPart
                        )

                        if (response.isSuccessful) {
                            exibirCarregamento(false)
                            Toast.makeText(this@FormCadastroActivity, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            exibirCarregamento(false)
                            // Exibe a mensagem de erro detalhada vinda do backend (ex: SENHA FRACA, CPF INVÁLIDO)
                            val erroMsg = response.errorBody()?.string() ?: "Erro de validação"
                            Toast.makeText(this@FormCadastroActivity, "Erro ao cadastrar: $erroMsg", Toast.LENGTH_LONG).show()
                        }

                    } catch (e: Exception) {
                        exibirCarregamento(false)
                        Toast.makeText(this@FormCadastroActivity, "Falha na conexão com o servidor.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        //limpar erro-------------------------------------------------------------------------------
        limparErroAoDigitar(binding.tieNomeCompleto, binding.tilNomeCompleto)
        limparErroAoDigitar(binding.tieCpf, binding.tilCpf)
        limparErroAoDigitar(binding.tieCelular, binding.tilCelular)
        limparErroAoDigitar(binding.tieEmail, binding.tilEmail)
        limparErroAoDigitar(binding.tieConfirmaEmail, binding.tilConfirmaEmail)
        limparErroAoDigitar(binding.tieCep, binding.tilCep)
        limparErroAoDigitar(binding.tieNumero, binding.tilNumero)
        limparErroAoDigitar(binding.tieSenha, binding.tilSenha)
        limparErroAoDigitar(binding.tieConfirmarSenha, binding.tilConfirmarSenha)
        //imagem de perfil--------------------------------------------------------------------------
        binding.imgFotoPerfil.setOnClickListener {
            selecionarImagemLauncher.launch("image/*")
        }
        //calendário--------------------------------------------------------------------------------
        binding.tieDtNasc.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Selecione sua data de nascimento")
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                // Converte a data selecionada (UTC) para o formato dd/MM/yyyy
                val dateFormated = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    .format(Date(selection))

                binding.tieDtNasc.setText(dateFormated)
                binding.tilDtNasc.error = null
            }

            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }

        //cpf---------------------------------------------------------------------------------------
        binding.tieCpf.addTextChangedListener(
            object : TextWatcher {
                private var isAtualizando = false
                override fun afterTextChanged(cpf: Editable?) {

                    if (isAtualizando) return
                    val cpfSemMascara = cpf.toString()
                        .replace(".", "")
                        .replace("-", "")


                    val cpfComMascara = aplicarMascaraCpf(cpfSemMascara)

                    isAtualizando = true
                    binding.tieCpf.setText(cpfComMascara)
                    binding.tieCpf.setSelection(cpfComMascara.length)
                    isAtualizando = false

                }
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }
                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                }
            }
        )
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
        binding.tieCelular.addTextChangedListener(
            object : TextWatcher{
                private var isAtualizando = false
                override fun afterTextChanged(whatsapp: Editable?) {
                    if (isAtualizando) return
                    val whatsappSemMascara =
                        whatsapp.toString().replace("(","")
                            .replace(")","").replace("-","")
                    val whatsappComMascara =
                        aplicarMascaraWhatsappDiego(whatsappSemMascara)
                    isAtualizando = true

                    binding.tieCelular.setText(whatsappComMascara)

                    binding.tieCelular.setSelection(whatsappComMascara.length)
                    isAtualizando = false
                }

                override fun beforeTextChanged(
                    p0: CharSequence?,
                    p1: Int,
                    p2: Int,
                    p3: Int
                ) {
                }
                override fun onTextChanged(
                    p0: CharSequence?,
                    p1: Int,
                    p2: Int,
                    p3: Int
                ) {
                }
            }
        )

    }
//METODOS------------------------------------------------------------------------------------
    private fun aplicarMascaraCpf(cpf: String): String {
        return when {
            cpf.length <= 3 -> cpf
            cpf.length <= 6 -> {
                "${cpf.substring(0, 3)}.${cpf.substring(3)}"

            }

            cpf.length <= 9 -> {

                "${cpf.substring(0, 3)}." +
                        "${cpf.substring(3, 6)}." +
                        "${cpf.substring(6)}"

            }

            else -> {

                "${cpf.substring(0, 3)}." +
                        "${cpf.substring(3, 6)}." +
                        "${cpf.substring(6, 9)}-" +
                        "${cpf.substring(9)}"

            }
        }
    }
    //----------------------------------------------------------------------------------------------
    private fun aplicarMascaraWhatsappDiego( whatsapp : String) :
            String{  //(21) 293.
        return when{
            whatsapp.length <= 2 -> whatsapp //(21)96457-2613

            whatsapp.length <= 7 ->{
                "(${whatsapp.substring(0,2)})${whatsapp.substring(2)}"
            }

            else ->{
                "(${whatsapp.substring(0,2)})"+
                        "${whatsapp.substring(2,7)}-${whatsapp.substring(7)}"
            }
        }
    }
    //----------------------------------------------------------------------------------------------
    private fun aplicarMascaraCep(cep: String): String {
        return when {
            cep.length <= 5 -> cep
            else -> {
                "${cep.substring(0, 5)}-${cep.substring(5)}"
            }
        }
    }
    //----------------------------------------------------------------------------------------------
    private fun validarFormulario(): Boolean {
        var isValid = true

        // Limpar erros anteriores
        binding.tilNomeCompleto.error = null
        binding.tilDtNasc.error = null
        binding.tilGenero.error = null
        binding.tilCpf.error = null
        binding.tilCelular.error = null
        binding.tilEmail.error = null
        binding.tilConfirmaEmail.error = null
        binding.tilCep.error = null
        binding.tilNumero.error = null
        binding.tilSenha.error = null
        binding.tilConfirmarSenha.error = null

        // Recuperar textos digitados
        val nome = binding.tieNomeCompleto.text.toString().trim()
        val dtNasc = binding.tieDtNasc.text.toString().trim()
        val cpf = binding.tieCpf.text.toString().trim()
        val celular = binding.tieCelular.text.toString().trim()
        val email = binding.tieEmail.text.toString().trim()
        val genero = binding.autoCompleteTextViewGenero.text.toString().trim()
        val confirmaEmail = binding.tieConfirmaEmail.text.toString().trim()
        val cep = binding.tieCep.text.toString().trim()
        val numero = binding.tieNumero.text.toString().trim()
        val senha = binding.tieSenha.text.toString()
        val confirmaSenha = binding.tieConfirmarSenha.text.toString()


        if (nome.isEmpty()) {
            binding.tilNomeCompleto.error = "Preencha seu nome"
            isValid = false
        }


        if (dtNasc.isEmpty()) {
            binding.tilDtNasc.error = "Selecione uma data"
            isValid = false
        }


        if (cpf.length < 14) {
            binding.tilCpf.error = "CPF incompleto"
            isValid = false
        }


        if (celular.length < 14) {
            binding.tilCelular.error = "Número incompleto"
            isValid = false
        }

        if(genero.isBlank() || genero == "Selecione uma opção"){
            binding.tilGenero.error = "Preencha o seu gênero"
            isValid = false
        }


        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "E-mail inválido"
            isValid = false
        } else if (email != confirmaEmail) {
            binding.tilConfirmaEmail.error = "Os e-mails não coincidem"
            isValid = false
        }

        // 7. CEP (9 caracteres com o traço)
        if (cep.length < 9) {
            binding.tilCep.error = "CEP incompleto"
            isValid = false
        }

        if (numero.isEmpty()) {
            binding.tilNumero.error = "Obrigatório"
            isValid = false
        }


        if (senha.length < 8) {
            binding.tilSenha.error = "A senha deve ter no mínimo 8 caracteres"
            isValid = false
        } else if (senha != confirmaSenha) {
            binding.tilConfirmarSenha.error = "As senhas não coincidem"
            isValid = false
        }

        return isValid
    }
    private fun limparErroAoDigitar(tie: com.google.android.material.textfield.TextInputEditText, til: com.google.android.material.textfield.TextInputLayout) {
        tie.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Remove o erro do layout assim que qualquer texto for digitado
                til.error = null
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }
    private fun criarTextoRequestBody(texto: String): RequestBody {
        return texto.toRequestBody("text/plain".toMediaTypeOrNull())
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
                        binding.tieBairro.setText(endereco.rua ?: "")
                        binding.tieNumero.requestFocus()
                    }
                } else {
                    exibirCarregamento(false)
                    android.widget.Toast.makeText(
                        this@FormCadastroActivity,
                        "CEP não encontrado.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                android.widget.Toast.makeText(
                    this@FormCadastroActivity,
                    "Erro ao buscar CEP. Verifique sua conexão.",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun criarImagemMultipart(uri: Uri): MultipartBody.Part? {
        val contentResolver = contentResolver
        val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        val bytes = inputStream.readBytes()
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())


        return MultipartBody.Part.createFormData("arquivoImagem", "foto_perfil.jpg", requestBody)
    }
    private fun exibirCarregamento(exibir: Boolean) {
        if (exibir) {
            binding.layoutCarregamento.visibility = View.VISIBLE
            binding.btnCadastrar.isEnabled = false
        } else {
            binding.layoutCarregamento.visibility = View.GONE
            binding.btnCadastrar.isEnabled = true
        }
    }

}