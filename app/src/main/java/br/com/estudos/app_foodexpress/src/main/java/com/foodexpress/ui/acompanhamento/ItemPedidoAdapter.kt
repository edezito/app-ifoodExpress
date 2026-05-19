package com.foodexpress.ui.acompanhamento

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.foodexpress.data.model.ItemPedido
import com.foodexpress.databinding.ItemPedidoResumoBinding
import com.foodexpress.utils.toBRL

class ItemPedidoAdapter :
    ListAdapter<ItemPedido, ItemPedidoAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPedidoResumoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val b: ItemPedidoResumoBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: ItemPedido) {
            b.tvQtd.text   = "${item.quantidade}×"
            b.tvNome.text  = item.produto?.nome ?: "Produto"
            b.tvPreco.text = (item.precoUnitario * item.quantidade).toBRL()
        }
    }

    companion object {
        val DiffCallback = object : DiffUtil.ItemCallback<ItemPedido>() {
            override fun areItemsTheSame(a: ItemPedido, b: ItemPedido) = a.id == b.id
            override fun areContentsTheSame(a: ItemPedido, b: ItemPedido) = a == b
        }
    }
}
