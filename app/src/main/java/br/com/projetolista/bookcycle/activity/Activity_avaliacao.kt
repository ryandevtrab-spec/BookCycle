package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.AvaliacaoRequestDto
import br.com.projetolista.bookcycle.apiConsume.response.AvaliacaoResponse
import br.com.projetolista.bookcycle.databinding.ActivityAvaliacaoBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Activity_avaliacao : AppCompatActivity() {

    private val binding by lazy {
        ActivityAvaliacaoBinding.inflate(layoutInflater)
    }

    // Variáveis para guardar os IDs que virão da tela anterior
    private var idRemetente: Int = -1
    private var idDestinatario: Int = -1

    private var idPedido: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        recuperarDadosDaIntent()
        configurarBotoesETela()
        binding.ivPerfil.setOnClickListener {
            val intent = Intent(this@Activity_avaliacao, UsuarioActivity::class.java)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //----------------------------RODAPÉ--------------------------------------------------------
        binding.ivVender.setOnClickListener {
            val intent = Intent(this@Activity_avaliacao, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivInicio.setOnClickListener {
            val intent  = Intent(this@Activity_avaliacao, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        //------------------------------------------------------------------------------------------
    }

    private fun recuperarDadosDaIntent() {
        // TODO: Quando você chamar esta Activity, lembre-se de passar esses dados no Intent!
        // Exemplo: intent.putExtra("ID_REMETENTE", 1)
        idRemetente = intent.getIntExtra("ID_REMETENTE", -1)
        idDestinatario = intent.getIntExtra("ID_DESTINATARIO", -1)
        idPedido = intent.getIntExtra("ID_PEDIDO", -1)
        val nomeVendedor = intent.getStringExtra("NOME_VENDEDOR") ?: "Vendedor"
        binding.tvVendedor.text = nomeVendedor
    }

    private fun configurarBotoesETela() {
        // Voltar
        binding.ivVoltar.setOnClickListener { finish() }

        // Mudar o texto conforme o usuário seleciona as estrelas
        binding.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            binding.tvNotaTexto.text = obterTextoDaNota(rating.toInt())
        }

        // Enviar
        binding.btnEnviar.setOnClickListener {
            enviarAvaliacaoParaBackend()
        }
    }

    private fun obterTextoDaNota(nota: Int): String {
        return when (nota) {
            1 -> "Péssimo"
            2 -> "Ruim"
            3 -> "Razoável"
            4 -> "Muito Bom"
            5 -> "Excelente!"
            else -> ""
        }
    }

    private fun enviarAvaliacaoParaBackend() {
        val notaSelecionada = binding.ratingBar.rating.toInt()
        val textoComentario = binding.etComentario.text.toString().trim()

        // Validação básica de tela
        if (notaSelecionada < 1) {
            Toast.makeText(this, "Por favor, dê uma nota ao vendedor.", Toast.LENGTH_SHORT).show()
            return
        }
        if (idRemetente == -1 || idDestinatario == -1) {
            Toast.makeText(this, "Erro: IDs de usuário inválidos.${idRemetente},${idDestinatario}", Toast.LENGTH_SHORT).show()
            return
        }

        // Monta o Request DTO
        val request = AvaliacaoRequestDto(
            idUsuarioRemetente = idRemetente,
            idUsuarioDestinatario = idDestinatario,
            nota = notaSelecionada,
            comentario = textoComentario
        )

        // Exibe o layout de carregamento transparente
        binding.layoutCarregamento.visibility = View.VISIBLE

        val call = RetrofitClient.api.enviarAvaliacao(request)

        call.enqueue(object : Callback<AvaliacaoResponse> {
            override fun onResponse(
                call: Call<AvaliacaoResponse>,
                response: Response<AvaliacaoResponse>
            ) {
                if (response.isSuccessful) {
                    // SUCESSO NA AVALIAÇÃO!
                    // Não escondemos o carregamento nem damos finish() ainda.
                    // Chamamos a atualização do status do pedido.
                    atualizarStatusPedido()
                } else {
                    // Falha na avaliação
                    binding.layoutCarregamento.visibility = View.GONE
                    Toast.makeText(this@Activity_avaliacao, "Erro ao enviar avaliação: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AvaliacaoResponse>, t: Throwable) {
                binding.layoutCarregamento.visibility = View.GONE
                Toast.makeText(this@Activity_avaliacao, "Falha na conexão: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun atualizarStatusPedido() {
        if (idPedido == -1) {
            // Se por acaso não tivermos o ID do pedido, avisa, tira o loading e fecha
            binding.layoutCarregamento.visibility = View.GONE
            Toast.makeText(this, "Avaliação enviada! (ID do pedido não encontrado para atualizar status)", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Inicia a coroutine para chamar o endpoint PATCH criado anteriormente
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.atualizarStatusParaAvaliado(idPedido)
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@Activity_avaliacao, "Avaliação enviada e pedido finalizado com sucesso!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@Activity_avaliacao, "Avaliação enviada, mas houve erro ao atualizar status do pedido.", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@Activity_avaliacao, "Avaliação salva, mas falha de rede ao atualizar status: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                // Independentemente do resultado da atualização do status, a avaliação já foi enviada.
                // Então escondemos o loading e fechamos a tela.
                binding.layoutCarregamento.visibility = View.GONE
                finish()
            }
        }
    }
}