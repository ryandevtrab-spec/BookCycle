package br.com.projetolista.bookcycle.activity

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import br.com.projetolista.bookcycle.adapter.ImagemAdapter
import br.com.projetolista.bookcycle.adapter.ImagemModelo
import br.com.projetolista.bookcycle.databinding.ActivityChamadoBinding
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class ChamadoActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityChamadoBinding.inflate(layoutInflater)
    }
    private val idPedido: Int by lazy {
        intent.getIntExtra("ID_PEDIDO",0)
    }
    private val imagemAdapter = ImagemAdapter()
    private val pickMultipleMedia = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        // 4. Este bloco é executado quando o usuário volta da galeria
        if (uris.isNotEmpty()) {
            // Converte a lista de Uri para a lista do nosso modelo
            val listaImagens = uris.map { ImagemModelo(uri = it) }

            // Envia a lista para o RecyclerView
            imagemAdapter.submitList(listaImagens)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        configurarRecycleView()
        //------------------------------------------------------------------------------------------
        // 1. Criar a lista de opções
        val opcoes = listOf("Atraso na entrega\n",
                            "Produto incorreto ou danificado\n",
                            "Status do pedido desatualizado\n",
                            "Cancelamento ou devolução\n",
                            "Erro ao atualizar dados do perfil\n",
                            "Erro ao carregar telas ou imagens\n" ,
                            "Dúvida geral\n",
                            "Sugestão de melhoria\n",
                            "Denúncia de usuário")

        // 2. Configurar o Adapter
        // Usamos um layout padrão do Android específico para dropdowns de 1 linha
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            opcoes
        )

        // 3. Atribuir o adapter ao AutoCompleteTextView
        binding.autoCompleteTextView.setAdapter(adapter)

        // 4. Capturar a opção escolhida
        binding.autoCompleteTextView.setOnItemClickListener { _, _, _, _ ->
            val itemSelecionado = binding.autoCompleteTextView.text.toString()

            if (itemSelecionado != "Selecione uma opção") {
                binding.tilEstado.error = null
            }
        }
        //------------------------------------------------------------------------------------------
        binding.cardAdicionarFoto.setOnClickListener {
            // Lança a intenção pedindo apenas imagens (ignora vídeos)
            pickMultipleMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.btnEnviarChamado.setOnClickListener {
            if (validarCampos()) {
                exibirCarregamento(true)
                enviarChamado()
            }
        }
    }
    private fun configurarRecycleView(){
        binding.rvFotosAnexadas.apply {
            layoutManager = LinearLayoutManager(
                this@ChamadoActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = imagemAdapter
        }
    }
    private fun validarCampos(): Boolean {
        var isValid = true
        val tipoProblema = binding.autoCompleteTextView.text.toString().trim()
        val descricao = binding.etDescricaoChamado.text.toString().trim()

        // 1. Validar Tipo de Problema (AutoCompleteTextView)
        if (tipoProblema.isEmpty() || tipoProblema == "Selecione uma opção") {
            binding.tilEstado.error = "Selecione o tipo de problema"
            isValid = false
        } else {
            binding.tilEstado.error = null
        }

        // 2. Validar Descrição
        if (descricao.isEmpty()) {
            binding.etDescricaoChamado.error = "A descrição não pode estar vazia"
            binding.etDescricaoChamado.requestFocus() // Foca no campo pro usuário digitar
            isValid = false
        } else if (descricao.length < 15) { // Exige um mínimo de caracteres para evitar descrições como "bug" ou "ajuda"
            binding.etDescricaoChamado.error = "Por favor, detalhe um pouco mais o problema (mín. 15 caracteres)."
            binding.etDescricaoChamado.requestFocus()
            isValid = false
        } else {
            binding.etDescricaoChamado.error = null
        }

        return isValid
    }
    private fun exibirCarregamento(exibir: Boolean) {
        if (exibir) {
            binding.layoutCarregamento.visibility = View.VISIBLE
            binding.btnEnviarChamado.isEnabled = false
        } else {
            binding.layoutCarregamento.visibility = View.GONE
            binding.btnEnviarChamado.isEnabled = true
        }
    }
    private fun enviarChamado() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 1. Pegando os textos da tela
                val tipoProblemaTexto = binding.autoCompleteTextView.text.toString().trim()
                val descricaoTexto = binding.etDescricaoChamado.text.toString().trim()

                // Definindo a prioridade com base na opção selecionada
                val prioridadeTexto = when (tipoProblemaTexto) {
                    "Produto incorreto ou danificado",
                    "Cancelamento ou devolução",
                    "Denúncia de usuário" -> "ALTA"

                    "Atraso na entrega",
                    "Erro ao carregar telas ou imagens",
                    "Status do pedido desatualizado" -> "MÉDIA"

                    "Dúvida geral",
                    "Sugestão de melhoria",
                    "Erro ao atualizar dados do perfil" -> "BAIXA"

                    else -> "MÉDIA"
                }



                // 2. Convertendo Strings para RequestBody
                val mediaTypeText = "text/plain".toMediaTypeOrNull()
                val tipoSolicitacaoBody = tipoProblemaTexto.toRequestBody(mediaTypeText)
                val descricaoBody = descricaoTexto.toRequestBody(mediaTypeText)
                val prioridadeBody = prioridadeTexto.toRequestBody(mediaTypeText)

                val idPedidoBody = if (idPedido>0){
                    idPedido.toString().toRequestBody(mediaTypeText)
                }else{
                    null
                }

                // 3. Processando as imagens selecionadas
                val listaParts = mutableListOf<MultipartBody.Part>()
                val listaUris = imagemAdapter.currentList.map { it.uri }

                for (uri in listaUris) {
                    val part = uriToMultipartBodyPart(uri)
                    if (part != null) {
                        listaParts.add(part)
                    }
                }

                // 4. Fazendo a requisição na API (Substitua ApiClient pela sua classe de Retrofit)
                val response = RetrofitClient.api.criarChamado(
                    idPedido = idPedidoBody,
                    tipoSolicitacao = tipoSolicitacaoBody,
                    descricao = descricaoBody,
                    prioridade = prioridadeBody,
                    imagens = listaParts.ifEmpty { null } // Passa null se a lista estiver vazia
                )

                // 5. Tratando a resposta na Thread Principal (UI Thread)
                withContext(Dispatchers.Main) {
                    exibirCarregamento(false)
                    if (response.isSuccessful) {
                        Toast.makeText(this@ChamadoActivity, "Chamado aberto com sucesso!", Toast.LENGTH_SHORT).show()
                        finish() // Fecha a tela e volta para a anterior
                    } else {
                        Toast.makeText(this@ChamadoActivity, "Erro ao abrir chamado.", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    exibirCarregamento(false)
                    Log.e("ERRO_CHAMADO", "A falha real foi: ${e.message}", e)
                    Toast.makeText(this@ChamadoActivity, "Erro de conexão: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Função auxiliar para converter a URI (da Galeria) em um MultipartBody.Part que o Retrofit entende
    private fun uriToMultipartBodyPart(uri: Uri): MultipartBody.Part? {
        return try {
            val contentResolver = contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null

            // Cria um arquivo temporário no cache do app
            val tempFile = File(cacheDir, "anexo_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(tempFile)

            // Copia a imagem da galeria para o arquivo temporário
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()

            // Prepara o Body
            val requestFile = tempFile.asRequestBody("image/*".toMediaTypeOrNull())

            // Importante: O nome "imagens" deve ser idêntico ao esperado no DTO do Spring Boot
            MultipartBody.Part.createFormData("imagens", tempFile.name, requestFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}