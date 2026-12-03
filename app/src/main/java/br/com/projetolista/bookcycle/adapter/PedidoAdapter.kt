package br.com.projetolista.bookcycle.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import br.com.projetolista.bookcycle.apiConsume.response.PedidoDtoResponse
import br.com.projetolista.bookcycle.databinding.ItemPedidoBinding
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.Locale

class PedidoAdapter : ListAdapter<PedidoDtoResponse, PedidoAdapter.PedidoViewHolder>(DIFF) {

    var itemClickPedido: ((posicao: Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        return PedidoViewHolder.create(parent, itemClickPedido)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        try {
            holder.bind(getItem(position), position)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<PedidoDtoResponse>() {
            override fun areItemsTheSame(
                oldItem: PedidoDtoResponse,
                newItem: PedidoDtoResponse
            ): Boolean {
                return oldItem.idPedido == newItem.idPedido
                return oldItem == newItem
            }

            override fun areContentsTheSame(
                oldItem: PedidoDtoResponse,
                newItem: PedidoDtoResponse
            ): Boolean {
                return oldItem == newItem
            }
        }
    }

    class PedidoViewHolder(
        private val binding: ItemPedidoBinding,
        private val itemClickPedido: ((posicao: Int) -> Unit)? = null
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pedido: PedidoDtoResponse, posicao: Int) {
            // Pega a data que vem da API ("2026-11-14")
            val dataApi = pedido.dataCompra

            if (!dataApi.isNullOrEmpty()) {
                try {
                    // Quebra a string "2026-11-14" usando o "-"
                    val partes = dataApi.split("-")
                    if (partes.size == 3) {
                        val ano = partes[0]
                        val mes = partes[1]
                        val dia = partes[2]
                        // Monta no formato DD/MM/YYYY
                        binding.tvDataCompra.text = "$dia/$mes/$ano"
                    } else {
                        binding.tvDataCompra.text = dataApi
                    }
                } catch (e: Exception) {
                    binding.tvDataCompra.text = dataApi
                }
            } else {
                binding.tvDataCompra.text = "__/__/____"
            }

            // Lógica de valores
            val total = pedido.livros.sumOf { it.preco }
            val formatador = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
            binding.tvValor.text = formatador.format(total).replace("R$", "").trim()

            binding.tvQtd.text = pedido.livros.size.toString()
            binding.tvStatus.text = pedido.statusPedido ?: "DESCONHECIDO"

            // Endereço
            if (pedido.endereco != null) {
                binding.tvCidade.text = "${pedido.endereco.cidade}, "
                binding.tvUf.text = pedido.endereco.estado
            } else {
                binding.tvCidade.text = "Endereço não "
                binding.tvUf.text = "informado"
            }

            // Ação de Clique na raiz do layout (o seu LinearLayout inteiro)
            binding.root.setOnClickListener {
                itemClickPedido?.invoke(posicao)
            }

            // Carregamento de imagem do primeiro livro com Glide
            val imagemUrl = pedido.livros.firstOrNull()?.imagem
            if (!imagemUrl.isNullOrEmpty()) {
                Glide.with(binding.sivFoto.context)
                    .load(imagemUrl)
                    .centerCrop()
                    .into(binding.sivFoto)
            } else {
                binding.sivFoto.setImageDrawable(null)
            }
        }

        companion object {
            fun create(
                parent: ViewGroup,
                itemClickPedido: ((posicao: Int) -> Unit)? = null
            ): PedidoViewHolder {
                val binding = ItemPedidoBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return PedidoViewHolder(binding, itemClickPedido)
            }
        }
    }
}