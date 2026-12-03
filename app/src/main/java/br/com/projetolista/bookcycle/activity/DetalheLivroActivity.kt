package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import br.com.projetolista.bookcycle.R
import br.com.projetolista.bookcycle.adapter.ImagemDetalheAdapter
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.apiConsume.request.FavoritoRequest
import br.com.projetolista.bookcycle.apiConsume.request.ListaFavoritosRequest
import br.com.projetolista.bookcycle.databinding.ActivityDetalheLivroBinding
import br.com.projetolista.bookcycle.modelo.LivroModelo
import coil.load
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import kotlin.jvm.java

class DetalheLivroActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityDetalheLivroBinding.inflate(layoutInflater)
    }
    private var livroSelecionado: LivroModelo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            livroSelecionado = intent.getSerializableExtra(
                "LIVRO_SELECIONADO",
                LivroModelo::class.java
            )
        }else{
            livroSelecionado = intent.getSerializableExtra("LIVRO_SELECIONADO")as? LivroModelo
        }
        val preferencias = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        val id_usuario_logado = preferencias.getInt("CH_ID", 0)
        val id_livro = livroSelecionado?.id_livro?.toInt()


        binding.btnPedido.setOnClickListener {
            val id_vendedor = livroSelecionado?.id_vendedor?.toInt()

            if (id_usuario_logado == id_vendedor){
                Toast.makeText(this, "Você não pode comprar o seu próprio livro!", Toast.LENGTH_SHORT).show()
            } else {


                val intent = Intent(this@DetalheLivroActivity, CriarPedidoActivity::class.java)

                val listaIds = ArrayList<Int>()
                if (id_livro != null) {
                    listaIds.add(id_livro)
                }

                intent.putIntegerArrayListExtra("IDS_LIVROS", listaIds)
                startActivity(intent)
            }
        }
        //------------------------------------------------------------------------------------------
        //-------------------------Adicionar-aos-favoritos------------------------------------------
        binding.sivFavorito.setOnClickListener {
            val id_vendedor = livroSelecionado?.id_vendedor
            val id_livro = livroSelecionado?.id_livro
            val id_usuario_logado = preferencias.getInt("CH_ID", 0)
            if (id_usuario_logado == id_vendedor){
                Toast.makeText(this, "Este livro é seu e não pode ser favoritado!",
                    Toast.LENGTH_SHORT).show()
            }else{
                val favotitar = FavoritoRequest(id_usuario_logado, id_livro)
                favoritarLivro(favotitar)
            }
        }
        //------------------------------------------------------------------------------------------
        //----------------------------APAGAR_LIVRO--------------------------------------------------
        val id_vendedor = livroSelecionado?.id_vendedor
        if (id_usuario_logado == id_vendedor){
            binding.btnApagar.visibility = View.VISIBLE

        }else{
            binding.btnApagar.visibility = View.GONE
        }
        binding.btnApagar.setOnClickListener {
            val id_vendedor = livroSelecionado?.id_vendedor
            val id_usuario_logado = preferencias.getInt("CH_ID", 0)
            val id_livro = livroSelecionado?.id_livro?:0.toInt()
            if (id_usuario_logado == id_vendedor){

                AlertDialog.Builder(this@DetalheLivroActivity)
                    .setTitle("Remover do catálogo!")
                    .setMessage("Tem certeza que deseja remover este livro do seu catálogo?")
                    .setPositiveButton("Sim") { dialog, _ ->

                        apagarLivro(id_livro)

                    }
                    .setNegativeButton("Cancelar", null)
                    .show()


                binding.btnApagar.visibility = View.VISIBLE

            }
        }
        binding.itemVendedor.setOnClickListener {
            val id = livroSelecionado?.id_vendedor?.toInt() ?: 0

            val intent = Intent(this@DetalheLivroActivity, TelaVendedorActivity::class.java)
            intent.putExtra("VENDEDOR_SELECIONADO", id)
            startActivity(intent)
        }

        binding.ivPerfilVendedor.setOnClickListener {

            val id = livroSelecionado?.id_vendedor?.toInt() ?: 0

            val intent = Intent(this@DetalheLivroActivity, TelaVendedorActivity::class.java)
            intent.putExtra("VENDEDOR_SELECIONADO", id)
            startActivity(intent)
        }
        //------------------------------------------------------------------------------------------
        //----------------------------VOLTAR--------------------------------------------------------
        binding.ivVoltar.setOnClickListener {
            finish()
        }
        //__________________________________________________________________________________________
        //_________________________BARRA_DE_NAVEGAÇÃO_______________________________________________
        binding.ivInicio.setOnClickListener {
            intent = Intent(this@DetalheLivroActivity, MainActivity::class.java)
            startActivity(intent)
        }
        binding.ivVender.setOnClickListener {
            intent = Intent(this@DetalheLivroActivity, CadLivroActivity::class.java)
            startActivity(intent)
        }
        binding.ivPerfil.setOnClickListener {
            intent = Intent(this@DetalheLivroActivity, UsuarioActivity::class.java)
            startActivity(intent)
        }
        //__________________________________________________________________________________________
        //__________________________________________________________________________________________

        binding.run {
            tvTitulo.text = livroSelecionado?.titulo
            tvAutor.text = livroSelecionado?.autor
            tvGenero.text = livroSelecionado?.disciplina_genero
            tvPreco.text = "R$ ${livroSelecionado?.preco}"
            tvNome.text = livroSelecionado?.nome_vendedor
            tvEmail.text = livroSelecionado?.email_vendedor
            Glide.with(sivFoto.context)
                .load(livroSelecionado?.imagem_perfil_vendedor)
                .into(binding.sivFoto)

            val imagens = livroSelecionado?.imagem
            if (!imagens.isNullOrEmpty()) {
                val adapterImagens = ImagemDetalheAdapter(imagens)
                rvLivro.adapter = adapterImagens
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val preferencias = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        val id_usuario_logado = preferencias.getInt("CH_ID", 0)
        val id_livro = livroSelecionado?.id_livro?.toInt()

        val verificar = FavoritoRequest(id_usuario_logado,id_livro)
        verificarFavorito(verificar)
    }
    private fun apagarLivro(idLivro: Int){
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.apagarLivro(idLivro)

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@DetalheLivroActivity,
                        "Livro Removido do catálogo !",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.btnApagar.visibility = View.GONE
                    intent = Intent(this@DetalheLivroActivity, MainActivity::class.java)
                    startActivity(intent)
                }else{
                    Toast.makeText(
                        this@DetalheLivroActivity,
                        "erro ao apagar livro!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("DetalheLivroActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@DetalheLivroActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    private fun favoritarLivro(fv: FavoritoRequest) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.favoritarLivro(fv)

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@DetalheLivroActivity,
                        "Adicionado aos Favoritos",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.sivFavorito.setImageResource(R.drawable.ic_favoritado)
                }else if (response.code() == 400) {
                    AlertDialog.Builder(this@DetalheLivroActivity)
                        .setTitle("Remover dos favoritos")
                        .setMessage("Tem certeza que deseja remover este livro dos favoritos?")
                        .setPositiveButton("Sim") { dialog, _ ->
                            desfavoritarLivro(fv)
                            binding.sivFavorito.setImageResource(R.drawable.ic_favorito)
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()

                }
                // ${response.errorBody().toString()}

            } catch (e: Exception) {
                Log.e("DetalheLivroActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@DetalheLivroActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    private fun desfavoritarLivro(fv: FavoritoRequest) {
        val idUsuario = fv.idUsuario ?: return
        val idLivro = fv.idLivro ?: return
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.desfavoritarLivro(idUsuario, idLivro)

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@DetalheLivroActivity,
                        "Removido dos Favoritos",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.sivFavorito.setImageResource(R.drawable.ic_favorito)
                }

            } catch (e: Exception) {
                Log.e("DetalheLivroActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@DetalheLivroActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun verificarFavorito (fv: FavoritoRequest) {

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.verificarFavorito(fv)

                if (response.isSuccessful) {
                    val isOk = response.body()?:false
                    if (isOk){
                        binding.sivFavorito.setImageResource(R.drawable.ic_favoritado)
                    }
                }

            } catch (e: Exception) {
                Log.e("DetalheLivroActivity", "Erro na API: ", e)
                Toast.makeText(
                    this@DetalheLivroActivity,
                    "Erro de conexão: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}