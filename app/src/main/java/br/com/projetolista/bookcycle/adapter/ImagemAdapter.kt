package br.com.projetolista.bookcycle.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import br.com.projetolista.bookcycle.databinding.ItemImagensLivroBinding
import com.bumptech.glide.Glide

class ImagemAdapter : ListAdapter<ImagemModelo, ImagemAdapter.ImagemViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImagemViewHolder {
        val binding = ItemImagensLivroBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ImagemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImagemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ImagemViewHolder(
        private val binding: ItemImagensLivroBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(imagem: ImagemModelo) {
            // Usa o Glide para carregar a URI da imagem no ImageView
            Glide.with(binding.imgFoto.context)
                .load(imagem.uri)
                .fitCenter()
                .into(binding.imgFoto)
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ImagemModelo>() {
            override fun areItemsTheSame(oldItem: ImagemModelo, newItem: ImagemModelo) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: ImagemModelo, newItem: ImagemModelo) =
                oldItem.uri == newItem.uri
        }
    }
}