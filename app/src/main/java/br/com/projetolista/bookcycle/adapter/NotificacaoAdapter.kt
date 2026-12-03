package br.com.projetolista.bookcycle.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.com.projetolista.bookcycle.apiConsume.response.NotificacaoResponse
import br.com.projetolista.bookcycle.databinding.ItemNotificacaoBinding
import com.bumptech.glide.Glide

class NotificacaoAdapter(private val notificacoes: List<NotificacaoResponse>) : RecyclerView.Adapter<NotificacaoAdapter.NotificacaoViewHolder>() {

    inner class NotificacaoViewHolder(val binding: ItemNotificacaoBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(notificacao: NotificacaoResponse) {
            // Define os textos
            binding.tvNome.text = notificacao.remetente.nomeUsuario

            // O ID no seu XML está como tvGenero, então usamos ele para exibir o texto da notificação
            binding.tvMensagem.text = notificacao.texto

            // Carrega a imagem com Glide
            Glide.with(binding.root.context)
                .load(notificacao.remetente.imagemPerfil)
                .centerCrop()
                // .placeholder(R.drawable.ic_perfil) // Descomente e coloque um ícone padrão caso a imagem seja null
                .into(binding.sivFoto)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificacaoViewHolder {
        val binding = ItemNotificacaoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NotificacaoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificacaoViewHolder, position: Int) {
        holder.bind(notificacoes[position])
    }

    override fun getItemCount(): Int = notificacoes.size
}