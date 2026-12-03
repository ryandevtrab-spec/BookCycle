package br.com.projetolista.bookcycle.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import br.com.projetolista.bookcycle.databinding.ItemImagemBinding
import coil.load

class ImagemDetalheAdapter(private val imagens: List<String>) : RecyclerView.Adapter<ImagemDetalheAdapter.ImagemDetalheViewHolder>() {

    inner class ImagemDetalheViewHolder(val binding: ItemImagemBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(url: String) {
            binding.sivFotoDetalhe.load(url) {
                crossfade(true)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImagemDetalheViewHolder {
        val binding = ItemImagemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImagemDetalheViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImagemDetalheViewHolder, position: Int) {
        holder.bind(imagens[position])
    }

    override fun getItemCount(): Int = imagens.size
}