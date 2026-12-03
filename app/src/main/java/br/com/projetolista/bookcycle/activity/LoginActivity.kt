package br.com.projetolista.bookcycle.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import br.com.projetolista.bookcycle.R
import br.com.projetolista.bookcycle.apiConsume.request.LoginRequest
import br.com.projetolista.bookcycle.apiConsume.RetrofitClient
import br.com.projetolista.bookcycle.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private val binding by lazy {
        ActivityLoginBinding.inflate(layoutInflater)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        val sharedPreference = getSharedPreferences("PREF_USER", MODE_PRIVATE)
        val logado = sharedPreference.getInt("CH_ID", -1)
        if(logado <=0){
            // Clique no Botão Entrar
            binding.btnEntrar.setOnClickListener {
                val login = binding.tieLogin.text.toString().trim()
                val senha = binding.tieSenha.text.toString().trim()
                var isValido = true

                if (login.isBlank()) {
                    isValido = false
                    binding.tilLogin.error = getString(R.string.msg_erro_campo_obg)
                } else {
                    binding.tilLogin.error = null
                }

                if (senha.isBlank()) {
                    isValido = false
                    binding.tilSenha.error = getString(R.string.msg_erro_campo_ogb)
                } else {
                    binding.tilSenha.error = null
                }

                if (isValido) {

                    realizarLogin(login,senha)
                }
            }

            // Clique para abrir a tela de Cadastro
            binding.tvCadastro.setOnClickListener {
                val intent = Intent(this@LoginActivity, FormCadastroActivity::class.java)
                startActivity(intent)
            }
        }else{
            intent = Intent(this@LoginActivity, MainActivity::class.java)
            startActivity(intent)
            finish()
        }


    }
    private fun realizarLogin(email: String, senha: String) {
        binding.btnEntrar.isEnabled = false

        lifecycleScope.launch {
            exibirCarregamento(true)
            try {
                val request = LoginRequest(
                    email = email,
                    senha = senha
                )

                val response =
                    RetrofitClient.api.realizarLogin(request)

                if (response.isSuccessful) {
                    exibirCarregamento(false)
                    val usuario = response.body()

                    if (usuario != null) {
                        val sharedPrefence = getSharedPreferences(
                            "PREF_USER",
                            MODE_PRIVATE
                        )
                        val editor = sharedPrefence.edit()
                        editor.putInt("CH_ID",usuario.idUsuario)
                        editor.putString("CH_NOME",usuario.nome_usuario)
                        editor.putString("CH_EMAIL",usuario.email)
                        editor.putString("CH_IMAGEM",usuario.imagemPerfil)

                        editor.commit()
                        Toast.makeText(
                            this@LoginActivity,
                            "Login realizado com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(
                            this@LoginActivity,
                            MainActivity::class.java
                        )

                        // Opcional: envia o ID para a próxima tela.
                        intent.putExtra(
                            "ID_USUARIO",
                            usuario.idUsuario
                        )

                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "A API não retornou os dados do usuário.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    exibirCarregamento(false)
                    Toast.makeText(
                        this@LoginActivity,
                        "E-mail ou senha incorretos. Código: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                exibirCarregamento(false)
                Toast.makeText(
                    this@LoginActivity,
                    "Erro ao conectar à API: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.btnEntrar.isEnabled = true
            }
        }
    }
    private fun exibirCarregamento(exibir: Boolean) {
        if (exibir) {
            binding.layoutCarregamento.visibility = View.VISIBLE
            binding.btnEntrar.isEnabled = false
        } else {
            binding.layoutCarregamento.visibility = View.GONE
            binding.btnEntrar.isEnabled = true
        }
    }
}
