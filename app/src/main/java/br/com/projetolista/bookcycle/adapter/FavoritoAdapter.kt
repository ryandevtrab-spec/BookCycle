package br.com.projetolista.bookcycle.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.com.projetolista.bookcycle.databinding.ItemFavoritoBinding
import br.com.projetolista.bookcycle.modelo.LivroModelo
import com.bumptech.glide.Glide

class FavoritoAdapter : ListAdapter<LivroModelo, FavoritoAdapter.LivroViewHolder>(DIFF) {
    var itemClickLivro: ((posicao: Int) -> Unit)? = null


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LivroViewHolder {
        return LivroViewHolder.create(parent, itemClickLivro)
    }
    override fun onBindViewHolder(
        holder: LivroViewHolder,
        position: Int
    ) {
        try {

            holder.bind(getItem(position), position)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<LivroModelo>() {
            override fun areItemsTheSame(
                oldItem: LivroModelo,
                newItem: LivroModelo
            ): Boolean {
                return oldItem.id_livro == newItem.id_livro
            }

            override fun areContentsTheSame(
                oldItem: LivroModelo,
                newItem: LivroModelo
            ): Boolean {
                return oldItem.id_livro == newItem.id_livro
            }
        }
    }



    class LivroViewHolder(

        private val itemLivroBinding: ItemFavoritoBinding,
        private val itemClickLivro: ((posicao: Int) -> Unit)? = null

    ) : RecyclerView.ViewHolder(itemLivroBinding.root) {

        fun bind(livro: LivroModelo, posicao: Int) {
            //oitavo passo
            itemLivroBinding.tvNomeLivro.text = livro.titulo
            itemLivroBinding.tvValor.text = livro.preco.toString()


            itemLivroBinding.llLivro.setOnClickListener {
                itemClickLivro?.invoke(posicao)

            }
            val imagens = livro.imagem
            if (!imagens.isNullOrEmpty()) {
                Glide.with(itemLivroBinding.sivFoto.context)
                    .load(imagens[0]) // Passa apenas uma URL em vez da lista inteira
                    .into(itemLivroBinding.sivFoto)
            }
        }
        companion object {

            fun create(
                parent: ViewGroup,
                itemClickLivro: ((posicao: Int) -> Unit)? = null
            ): LivroViewHolder {

                val itemLivroBinding = ItemFavoritoBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return LivroViewHolder(itemLivroBinding, itemClickLivro)
            }
        }

    }
}
