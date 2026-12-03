package br.com.projetolista.bookcycle.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.com.projetolista.bookcycle.apiConsume.response.LivroPedidoDtoResponse
import br.com.projetolista.bookcycle.databinding.ItemLivroPedidoBinding
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.Locale

// 1. Passamos a função de clique no construtor. Ela agora devolve o LivroPedidoDtoResponse
class LivroPedidoAdapter(
    private val onItemClicked: (LivroPedidoDtoResponse) -> Unit
) : ListAdapter<LivroPedidoDtoResponse, LivroPedidoAdapter.LivroViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder {
        val binding = ItemLivroPedidoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LivroViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LivroViewHolder(
        private val binding: ItemLivroPedidoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(livro: LivroPedidoDtoResponse) {
            binding.tvTituloLivro.text = livro.titulo

            val formatador = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
            binding.tvPrecoLivro.text = formatador.format(livro.preco)

            Glide.with(binding.ivCapaLivro.context)
                .load(livro.imagem)
                .centerCrop()
                .into(binding.ivCapaLivro)

            // 2. Aciona o listener passando o livro inteiro
            binding.root.setOnClickListener {
                onItemClicked(livro)
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<LivroPedidoDtoResponse>() {
            override fun areItemsTheSame(oldItem: LivroPedidoDtoResponse, newItem: LivroPedidoDtoResponse) = oldItem.idLivro == newItem.idLivro
            override fun areContentsTheSame(oldItem: LivroPedidoDtoResponse, newItem: LivroPedidoDtoResponse) = oldItem == newItem
        }
    }
}