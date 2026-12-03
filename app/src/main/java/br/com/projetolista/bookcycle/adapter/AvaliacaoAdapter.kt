package br.com.projetolista.bookcycle.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.com.projetolista.bookcycle.apiConsume.response.AvaliacaoResponse
import br.com.projetolista.bookcycle.databinding.ItemAvaliacaoBinding
import com.bumptech.glide.Glide


class AvaliacaoAdapter : RecyclerView.Adapter<AvaliacaoAdapter.AvaliacaoViewHolder>() {

    private var listaAvaliacoes: List<AvaliacaoResponse> = emptyList()

    fun submitList(lista: List<AvaliacaoResponse>) {
        this.listaAvaliacoes = lista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvaliacaoViewHolder {
        val binding = ItemAvaliacaoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AvaliacaoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AvaliacaoViewHolder, position: Int) {
        val avaliacao = listaAvaliacoes[position]
        holder.bind(avaliacao)
    }

    override fun getItemCount(): Int = listaAvaliacoes.size

    inner class AvaliacaoViewHolder(private val binding: ItemAvaliacaoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(avaliacao: AvaliacaoResponse) {
            // Nome do avaliador
            binding.tvNome.text = avaliacao.nomeRemetente ?: "Usuário anônimo"

            // O comentário vai no TextView que você chamou de tvGenero
            binding.tvGenero.text = avaliacao.comentario ?: "Sem comentário."

            // Estrelas (RatingBar exige Float)
            binding.ratingBar.rating = avaliacao.nota.toFloat()

            // Carregar a imagem do perfil com Glide
            if (!avaliacao.imagemRemetente.isNullOrEmpty()) {
                Glide.with(binding.root.context)
                    .load(avaliacao.imagemRemetente)
                    .centerCrop()
                    // .placeholder(R.drawable.ic_perfil_padrao) // Opcional: imagem enquanto carrega
                    .into(binding.sivFoto)
            }
        }
    }
}