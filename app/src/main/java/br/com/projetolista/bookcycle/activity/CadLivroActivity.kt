package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.R
import br.com.projetolista.bookcycle.adapter.ImagemAdapter
import br.com.projetolista.bookcycle.adapter.ImagemModelo
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.IsbnRequest
import br.com.projetolista.bookcycle.databinding.ActivityCadLivroBinding
import kotlinx.coroutines.launch
import androidx.activity.result.PickVisualMediaRequest
import br.com.projetolista.bookcycle.apiConsume.request.LivroRequest
import br.com.projetolista.bookcycle.modelo.LivroModelo
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlin.toString

class CadLivroActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityCadLivroBinding.inflate(layoutInflater)
    }
    //----------------------------------------------------------------------------------------------
    private val imagemAdapter = ImagemAdapter()


    // 1. Registra o lançador da galeria com o limite máximo de 10 imagens
    private val pickMultipleMedia = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        // 4. Este bloco é executado quando o usuário volta da galeria
        if (uris.isNotEmpty()) {
            // Converte a lista de Uri para a lista do nosso modelo
            val listaImagens = uris.map { ImagemModelo(uri = it) }

            // Envia a lista para o RecyclerView
            imagemAdapter.submitList(listaImagens)
        } else {
            // O usuário fechou a galeria sem selecionar nada
        }
    }
    //----------------------------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        binding.sivNotificacao.setOnClickListener {
            intent = Intent(this@CadLivroActivity, NotificacaoActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //----------------------------VOLTAR--------------------------------------------------------
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------

        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@CadLivroActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@CadLivroActivity, MainActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //------------------------------------------------------------------------------------------
        binding.btnsalvar.setOnClickListener {
            // Recupera a lista de URIs selecionadas do seu adapter (ou da variável onde você guarda essa lista)
            val urisSelecionadas: List<Uri> = imagemAdapter.currentList.map { it.uri }

            lifecycleScope.launch {

                if (validarFormulario(urisSelecionadas)) {
                    //------------------------------------------------------------------------------
                    cadastrarLivro()
                }
            }
        }


        //------------------------------------------------------------------------------------------
        // 2. Configura o RecyclerView
        binding.rvCadLivro.apply {
            layoutManager = LinearLayoutManager(
                this@CadLivroActivity, LinearLayoutManager.HORIZONTAL, false)
            // Se preferir uma grade: layoutManager = GridLayoutManager(this@SuaActivity, 3)
            adapter = imagemAdapter
        }

        // 3. Configura o botão que vai abrir a galeria
        binding.btnAbrirGaleria.setOnClickListener {
            // Lança a intenção pedindo apenas imagens (ignora vídeos)
            pickMultipleMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        //------------------------------------------------------------------------------------------
        //limpar erro-------------------------------------------------------------------------------
        limparErroAoDigitar(binding.tieTitulo, binding.tilTitulo)
        limparErroAoDigitar(binding.tieAutor, binding.tilAutor)
        limparErroAoDigitar(binding.tieGenero, binding.tilGenero)
        limparErroAoDigitar(binding.tieIsbn,binding.tilIsbn)
        limparErroAoDigitar(binding.tieSinopse, binding.tilSinopse)
        limparErroAoDigitar(binding.tieAnoPublicacao, binding.tilAnoPublicacao)
        limparErroAoDigitar(binding.tieDescricao, binding.tilDescricao)
        limparErroAoDigitar(binding.tiePreco,binding.tilPreco)
        //------------------------------------------------------------------------------------------
        // 1. Criar a lista de opções
        val opcoes = listOf("Selecione uma opção", "Novo", "Semi-novo", "Usado")
        val opcoes2 = listOf("Selecione uma opção", "Didático", "Paradidático")

        // 2. Configurar o Adapter
        // Usamos um layout padrão do Android específico para dropdowns de 1 linha
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            opcoes
        )
        //------------------------------------------------------------------------------------------
        val adapter2 = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            opcoes2
        )
        // 3. Atribuir o adapter ao AutoCompleteTextView
        binding.autoCompleteTextView.setAdapter(adapter)
        binding.autoCompleteTextViewTipo.setAdapter(adapter2)

        // 4. Capturar a opção escolhida
        binding.autoCompleteTextView.setOnItemClickListener { _, _, _, _ ->
            val itemSelecionado = binding.autoCompleteTextView.text.toString()

            if (itemSelecionado != "Selecione uma opção") {
                binding.tilEstado.error = null
            }
        }
        binding.autoCompleteTextViewTipo.setOnItemClickListener { _, _, _, _ ->
            val itemSelecionado = binding.autoCompleteTextViewTipo.text.toString()

            if (itemSelecionado != "Selecione uma opção") {
                binding.tilTipo.error = null
            }
        }
        //------------------------------------------------------------------------------------------
        binding.btnScanIsbn.setOnClickListener{
            val intent = Intent(this@CadLivroActivity, CameraActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //CADASTRAR LIVRO


        //------------------------------------------------------------------------------------------

    }

    override fun onResume() {
        super.onResume()

        val preferencias = getSharedPreferences("PREF_ISBN", MODE_PRIVATE)
        val cd = preferencias.getString("CH_ISBN", null)

        // Só executa a pesquisa se houver um ISBN válido armazenado
        if (!cd.isNullOrEmpty()) {
            pesquisarIsbn(cd)
            Toast.makeText(this, "ISBN lido: $cd", Toast.LENGTH_SHORT).show()
            // Limpa o ISBN para evitar que a busca rode novamente sozinha ao reabrir a tela
            preferencias.edit().remove("CH_ISBN").apply()
        }
    }

    private fun pesquisarIsbn(isbn: String) {
        lifecycleScope.launch {
            try {
                val request = IsbnRequest(isbn)
                val response = RetrofitClient.api.pesquisarIsbn(request)

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {
                        binding.tieTitulo.setText(result.titulo ?: "")
                        binding.tieAutor.setText(result.autor ?: "")
                        binding.tieGenero.setText(result.generos ?: "")
                        binding.tieIsbn.setText(result.isbn ?: "")
                        binding.tieSinopse.setText(result.sinopse ?: "")
                        binding.tieAnoPublicacao.setText(result.ano ?: "")


                    }
                } else {
                    android.widget.Toast.makeText(
                        this@CadLivroActivity,
                        "Livro não encontrado no sistema.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                android.widget.Toast.makeText(
                    this@CadLivroActivity,
                    "Erro ao buscar Livro. Verifique sua conexão.",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun cadastrarLivro() {
        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        val idUsuario = sharedPreference.getInt("CH_ID", -1)

        if (idUsuario == -1) {
            Toast.makeText(this, "Usuário não autenticado.", Toast.LENGTH_SHORT).show()
            return
        }
        val anoPublicacao = binding.tieAnoPublicacao.text.toString().trim()
        val sinopse = binding.tieSinopse.text.toString().trim()
        val descricaoTexto = binding.tieDescricao.text.toString().trim()
        val generoTexto = binding.tieGenero.text.toString().trim()
        val descricaoFormatada = """
    $descricaoTexto
    
    ━━━━━━━━━━━━━━━━━━━━
    Genero:
    $generoTexto
    
    ━━━━━━━━━━━━━━━━━━━━
    Sinopse:
    $sinopse
    
    Ano de Publicação:
    $anoPublicacao
""".trimIndent()
        // 1. Recupera e converte os campos de texto
        val titulo = binding.tieTitulo.text.toString().trim().toPlainRequestBody()
        val autor = binding.tieAutor.text.toString().trim().toPlainRequestBody()
        val isbn = binding.tieIsbn.text.toString().trim().toPlainRequestBody()
        val estado = binding.autoCompleteTextView.text.toString().trim().toPlainRequestBody()
        val descricao = descricaoFormatada.toPlainRequestBody()
        val genero = generoTexto.toPlainRequestBody()
        val tipo = binding.autoCompleteTextViewTipo.text.toString().toPlainRequestBody()
        val preco = binding.tiePreco.text.toString().trim().toPlainRequestBody()

        // 2. Converte as URIs em Lista de MultipartBody.Part
        val urisSelecionadas = imagemAdapter.currentList.map { it.uri }
        val partesImagens = urisSelecionadas.mapNotNull { uri ->
            uriToMultipartBodyPart(uri, "arquivoImagens")
        }

        // 3. Executa a requisição na Coroutine
        lifecycleScope.launch {
            exibirCarregamento(true)
            try {
                val response = RetrofitClient.api.postarLivro(
                    idUsuario = idUsuario,
                    titulo = titulo,
                    autor = autor,
                    tipo = tipo,
                    genero = genero,
                    isbn = isbn,
                    preco = preco,
                    estado = estado,
                    descricao = descricao,
                    arquivoImagens = partesImagens
                )

                if (response.isSuccessful) {
                    exibirCarregamento(false)
                    Toast.makeText(this@CadLivroActivity, "Livro publicado com sucesso!", Toast.LENGTH_SHORT).show()
                    finish()
                    intent = Intent(this@CadLivroActivity, MainActivity::class.java)
                    startActivity(intent)
                } else {
                    exibirCarregamento(false)
                    Toast.makeText(this@CadLivroActivity, "Erro ao cadastrar: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                Toast.makeText(this@CadLivroActivity, "Erro de rede: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private suspend fun validarFormulario(uris: List<Uri>): Boolean {
        var isValid = true

        // Limpar erros anteriores
        binding.tilTitulo.error = null
        binding.tilAutor.error = null
        binding.tilGenero.error = null
        binding.tilIsbn.error = null
        binding.tilEstado.error = null
        binding.tilTipo.error = null
        binding.tilSinopse.error = null
        binding.tilAnoPublicacao.error = null
        binding.tilDescricao.error = null
        binding.tvErroImagem.text = null
        binding.tvErroImagem.visibility = View.GONE

        // Recuperar textos digitados
        val titulo = binding.tieTitulo.text.toString().trim()
        val autor = binding.tieAutor.text.toString().trim()
        val genero = binding.tieGenero.text.toString().trim()
        val isbn = binding.tieIsbn.text.toString().trim()
        val estado = binding.autoCompleteTextView.text.toString().trim()
        val tipo = binding.autoCompleteTextViewTipo.text.toString().trim()
        val sinopse = binding.tieSinopse.text.toString().trim()
        val anoPublicacao = binding.tieAnoPublicacao.text.toString().trim()
        val descricao = binding.tieDescricao.text.toString().trim()
        val preco = binding.tiePreco.text.toString().trim()


        if (titulo.isBlank()) {
            binding.tilTitulo.error = "Preencha o título"
            isValid = false
        }
        if (autor.isBlank()) {
            binding.tilAutor.error = "Preencha o nome do autor(a)"
            isValid = false
        }
        if (genero.isBlank()) {
            binding.tilGenero.error = "Preencha o gênero"
            isValid = false
        }
        if (isbn.isBlank()) {
            binding.tilIsbn.error = "Preencha o isbn"
            isValid = false
        }else{
            if (!validarIsbn(isbn)) {
                isValid = false
                binding.tilIsbn.error = "ISBN inválido"
            }
        }
        if(estado.isBlank() || estado == "Selecione uma opção"){
            binding.tilEstado.error = "Selecione o estado do livro"
            isValid = false
        }
        if(tipo.isBlank() || tipo == "Selecione uma opção"){
            binding.tilTipo.error = "Selecione um tipo"
            isValid = false
        }

        if (sinopse.isBlank()) {
            binding.tilSinopse.error = "Preencha a sinopse"
            isValid = false
        }
        if (anoPublicacao.isBlank()) {
            binding.tilAnoPublicacao.error = "Preencha o ano de publicação"
            isValid = false
        }
        if (descricao.isBlank()) {
            binding.tilDescricao.error = "Preencha a descrição"
            isValid = false
        }
        if (preco.isBlank()) {
            binding.tilPreco.error = "Preencha o preço"
            isValid = false
        }
        if (uris.isEmpty()) {
            isValid = false
            binding.tvErroImagem.text = "Selecione no mínimo uma imagem"
            binding.tvErroImagem.visibility = View.VISIBLE
        }

        return isValid
    }
    private suspend fun validarIsbn(isbn: String): Boolean {
        return try {
            val request = IsbnRequest(isbn)
            val response = RetrofitClient.api.pesquisarIsbn(request)

            if (response.isSuccessful) {
                true
            } else {
                Toast.makeText(
                    this@CadLivroActivity,
                    "Livro não encontrado ou ISBN inválido.",
                    Toast.LENGTH_SHORT
                ).show()

                false
            }
        } catch (e: Exception) {
            Toast.makeText(
                this@CadLivroActivity,
                "Erro ao buscar livro. Verifique sua conexão.",
                Toast.LENGTH_SHORT
            ).show()

            false
        }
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
    private fun uriToMultipartBodyPart(uri: Uri, paramName: String): MultipartBody.Part? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val bytes = inputStream.readBytes()
            inputStream.close()

            val requestFile = bytes.toRequestBody(
                contentResolver.getType(uri)?.toMediaTypeOrNull()
            )

            MultipartBody.Part.createFormData(paramName, "imagem_${System.currentTimeMillis()}.jpg", requestFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Função auxiliar para converter String simples em RequestBody
    private fun String.toPlainRequestBody(): RequestBody {
        return this.toRequestBody("text/plain".toMediaTypeOrNull())
    }
    private fun exibirCarregamento(exibir: Boolean) {
        if (exibir) {
            binding.layoutCarregamento.visibility = View.VISIBLE
            binding.btnsalvar.isEnabled = false
        } else {
            binding.layoutCarregamento.visibility = View.GONE
            binding.btnsalvar.isEnabled = true
        }
    }
}